package service;

import dao.CostRecordDao;
import dao.CostRecordDaoImpl;
import dao.UserDao;
import dao.UserDaoImpl;
import entity.CostRecord;
import entity.User;

import java.util.List;

/**
 * 消费服务：处理消费记录的新增、查询、金额计算等逻辑
 */
public class CostService {
    private CostRecordDao costRecordDao = new CostRecordDaoImpl();
    private UserDao userDao = new UserDaoImpl();

    /**
     * 新增消费记录（并扣减用户余额）
     * @param userId 用户ID
     * @param costAmount 消费金额
     * @param seatId 座位ID
     * @param currentUser 当前登录用户
     * @return 操作成功返回true，失败返回false
     */
    public boolean addCostRecord(int recordId, int userId, double costAmount, int seatId, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        // 1. 查询用户当前余额（原有逻辑不变）
        User user = userDao.findById(userId, currentUser);
        if (user == null) {
            System.err.println("用户不存在：userId=" + userId);
            return false;
        }
        // 2. 验证余额是否足够（原有逻辑不变）
        if (user.getBalance() < costAmount) {
            System.err.println("余额不足：当前余额=" + user.getBalance() + "，消费金额=" + costAmount);
            return false;
        }
        // 3. 扣减余额（原有逻辑不变）
        boolean balanceUpdated = new UserService().updateUserBalance(userId, user.getBalance() - costAmount, currentUser);
        if (!balanceUpdated) {
            System.err.println("余额扣减失败");
            return false;
        }
        int maxId = costRecordDao.findMaxRecordId(currentUser);
        int newRecordId = maxId + 1; // 确保自增唯一

        // 新增消费记录（传入生成的recordId）
        CostRecord record = new CostRecord(newRecordId, userId, costAmount, null, seatId); // 时间由数据库生成
        int rows = costRecordDao.addCostRecord(record, currentUser);
        return rows > 0;
    }
    /**
     * 根据用户ID查询消费记录
     * @param userId 用户ID
     * @param currentUser 当前登录用户
     * @return 消费记录列表
     */
    public List<CostRecord> getCostRecordsByUserId(int userId, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return costRecordDao.findByUserId(userId, currentUser);
    }

    /**
     * 查询所有消费记录（仅管理员可操作）
     * @param currentUser 当前登录用户
     * @return 消费记录列表
     */
    public List<CostRecord> getAllCostRecords(User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        // 应用层验证管理员权限
        if (currentUser.getUserType() != 1) {
            System.err.println("无权限：仅管理员可查看所有消费记录");
            return null;
        }
        return costRecordDao.findAll(currentUser);
    }

    /**
     * 根据记录ID查询消费记录
     * @param recordId 记录ID
     * @param currentUser 当前登录用户
     * @return 消费记录对象
     */
    public CostRecord getCostRecordById(int recordId, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return costRecordDao.findById(recordId, currentUser);
    }

    /**
     * 计算今日总消费（管理员权限）
     * @param currentUser 当前登录用户（管理员）
     * @return 今日总消费金额
     */
    public double getTodayTotalCost(User currentUser) {
        if (currentUser == null || currentUser.getUserType() != 1) {
            System.err.println("无权限：仅管理员可查看今日总消费");
            return 0.0;
        }
        // 修复：调用costRecordDao的findAll方法
        List<CostRecord> allRecords = costRecordDao.findAll(currentUser);
        if (allRecords == null || allRecords.isEmpty()) {
            return 0.0;
        }
        // 过滤今日的记录并求和（实际项目建议用SQL的DATE函数优化）
        long today = System.currentTimeMillis() - 24 * 60 * 60 * 1000;
        return allRecords.stream()
                .filter(record -> record.getCostTime() != null && record.getCostTime().getTime() >= today)
                .mapToDouble(CostRecord::getCostAmount)
                .sum();
    }
}