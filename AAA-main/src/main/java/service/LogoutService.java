package service;

import dao.LoginRecordDao;
import dao.LoginRecordDaoImpl;
import entity.LoginRecord;
import entity.User;

import java.util.Date;
import java.util.List;

/**
 * 登出服务：处理用户登出逻辑、更新登出时间、释放座位、计算消费
 */
public class LogoutService {
    private LoginRecordDao loginRecordDao = new LoginRecordDaoImpl();
    private SeatService seatService = new SeatService();
    private CostService costService = new CostService();
    private RateService rateService = new RateService();

    /**
     * 用户登出核心逻辑：更新登出时间 + 释放座位 + 计算消费
     * @param currentUser 当前登录用户
     * @param seatId 占用的座位ID
     * @return 登出成功返回true，失败返回false
     */
    public boolean logout(User currentUser, int seatId) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        try {
            // 1. 获取用户最后一条登录记录（未登出的）
            List<LoginRecord> records = loginRecordDao.findByUserId(currentUser.getUserId(), currentUser);
            if (records == null || records.isEmpty()) {
                System.err.println("无登录记录，无法登出");
                return false;
            }
            // 修复：获取最新的登录记录（确保是当前登录的记录）
            LoginRecord lastRecord = records.get(0);
            if (lastRecord.getLogoutTime() != null) {
                System.err.println("该记录已登出，无法重复操作");
                return false;
            }

            // 2. 更新登出时间（原有逻辑不变）
            boolean logoutTimeUpdated = updateLogoutTime(lastRecord.getRecordId(), new Date(), currentUser);
            if (!logoutTimeUpdated) {
                System.err.println("更新登出时间失败");
                return false;
            }

            // 3. 释放座位（原有逻辑不变）
            boolean seatReleased = seatService.releaseSeat(seatId, currentUser);
            if (!seatReleased) {
                System.err.println("释放座位失败");
                return false;
            }

            // 4. 计算消费金额（原有逻辑不变）
            int seatType = seatService.getSeatById(seatId, currentUser).getSeatType();
            double hourlyRate = rateService.getRateBySeatType(seatType, currentUser).getHourlyRate();
            double costAmount = hourlyRate; // 实际应按登录时长计算

            // 5. 新增消费记录（修复：传入登录记录的recordId）
            boolean costRecordAdded = costService.addCostRecord(
                    lastRecord.getRecordId(), // 关键：传递登录记录的record_id
                    currentUser.getUserId(),
                    costAmount,
                    seatId,
                    currentUser
            );
            if (!costRecordAdded) {
                System.err.println("新增消费记录失败");
                return false;
            }

            return true;
        } catch (Exception e) {
            System.err.println("登出失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    /**
     * 更新登录记录的登出时间
     * @param recordId 记录ID
     * @param logoutTime 登出时间
     * @param currentUser 当前登录用户
     * @return 更新成功返回true，失败返回false
     */
    private boolean updateLogoutTime(int recordId, Date logoutTime, User currentUser) {
        int rows = loginRecordDao.updateLogoutTime(recordId, logoutTime, currentUser);
        return rows > 0;
    }
}