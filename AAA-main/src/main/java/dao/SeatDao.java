package dao;

import entity.Seat;
import entity.User;
import java.util.List;

/**
 * 座位DAO接口
 */
public interface SeatDao {
    /**
     * 根据座位ID查询座位
     * @param seatId 座位ID
     * @param currentUser 当前登录用户
     * @return 座位对象
     */
    Seat findById(int seatId, User currentUser);

    /**
     * 根据座位状态查询座位（空闲/占用）
     * @param status 状态（0=空闲，1=占用）
     * @param currentUser 当前登录用户
     * @return 座位列表
     */
    List<Seat> findByStatus(int status, User currentUser);

    /**
     * 添加座位（管理员权限）
     * @param seat 座位对象
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int addSeat(Seat seat, User currentUser);

    /**
     * 更新座位状态（占用/释放）
     * @param seatId 座位ID
     * @param status 状态（0=空闲，1=占用）
     * @param userId 用户ID（占用时赋值，释放时置0）
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int updateSeatStatus(int seatId, int status, int userId, User currentUser);

    /**
     * 查询所有座位
     * @param currentUser 当前登录用户
     * @return 座位列表
     */
    List<Seat> findAll(User currentUser);
}