package service;

import dao.SeatDao;
import dao.SeatDaoImpl;
import entity.Seat;
import entity.User;

import java.util.List;

/**
 * 座位服务：处理座位的查询、状态更新、新增等逻辑
 */
public class SeatService {
    private SeatDao seatDao = new SeatDaoImpl();

    /**
     * 根据座位ID查询座位信息
     * @param seatId 座位ID
     * @param currentUser 当前登录用户
     * @return 座位对象
     */
    public Seat getSeatById(int seatId, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return seatDao.findById(seatId, currentUser);
    }

    /**
     * 根据座位状态查询座位（空闲/占用）
     * @param status 状态：0=空闲，1=占用
     * @param currentUser 当前登录用户
     * @return 座位列表
     */
    public List<Seat> getSeatsByStatus(int status, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return seatDao.findByStatus(status, currentUser);
    }

    /**
     * 新增座位（仅管理员可操作）
     * @param seat 座位对象
     * @param currentUser 当前登录用户（管理员）
     * @return 新增成功返回true，失败返回false
     */
    public boolean addSeat(Seat seat, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        // 应用层验证管理员权限
        if (currentUser.getUserType() != 1) {
            System.err.println("无权限：仅管理员可新增座位");
            return false;
        }
        int rows = seatDao.addSeat(seat, currentUser);
        return rows > 0;
    }

    /**
     * 更新座位状态（占用/释放）
     * @param seatId 座位ID
     * @param status 状态：0=空闲，1=占用
     * @param userId 用户ID（占用时为用户ID，释放时为0）
     * @param currentUser 当前登录用户
     * @return 更新成功返回true，失败返回false
     */
    public boolean updateSeatStatus(int seatId, int status, int userId, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        int rows = seatDao.updateSeatStatus(seatId, status, userId, currentUser);
        return rows > 0;
    }

    /**
     * 查询所有座位
     * @param currentUser 当前登录用户
     * @return 座位列表
     */
    public List<Seat> getAllSeats(User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return seatDao.findAll(currentUser);
    }

    /**
     * 占用座位（业务封装：更新状态为占用，并关联用户ID）
     * @param seatId 座位ID
     * @param userId 用户ID
     * @param currentUser 当前登录用户
     * @return 操作成功返回true，失败返回false
     */
    public boolean occupySeat(int seatId, int userId, User currentUser) {
        // 新增校验：检查座位是否已被占用
        Seat seat = getSeatById(seatId, currentUser);
        if (seat == null) {
            System.err.println("座位不存在");
            return false;
        }
        if (seat.getStatus() == 1) {
            System.err.println("座位" + seatId + "已被占用，无法重复占用");
            return false;
        }
        return updateSeatStatus(seatId, 1, userId, currentUser);
    }

    /**
     * 释放座位（【修改】强化权限验证：只有座位所属用户才能释放）
     * @param seatId 座位ID
     * @param currentUser 当前登录用户
     * @return 操作成功返回true，失败返回false
     */
    public boolean releaseSeat(int seatId, User currentUser) {
        // 1. 查询座位信息，获取当前占用的用户ID
        Seat seat = getSeatById(seatId, currentUser);
        if (seat == null) {
            System.err.println("座位不存在");
            return false;
        }
        // 2. 【新增】验证座位是否被当前用户占用（核心权限控制）
        if (seat.getUserId() != currentUser.getUserId()) {
            System.err.println("无法释放座位" + seatId + "：该座位不属于当前用户");
            return false;
        }
        // 3. 验证座位是否处于占用状态
        if (seat.getStatus() == 0) {
            System.err.println("座位" + seatId + "当前未被占用");
            return false;
        }
        // 4. 验证通过，释放座位（状态设为0，用户ID设为0）
        return updateSeatStatus(seatId, 0, 0, currentUser);
    }
}