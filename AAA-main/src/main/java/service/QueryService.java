package service;

import entity.CostRecord;
import entity.LoginRecord;
import entity.Seat;
import entity.User;
import entity.Rate;


import java.util.List;

/**
 * 查询服务：统一封装各类查询逻辑，简化上层调用
 */
public class QueryService {
    private UserService userService = new UserService();
    private CostService costService = new CostService();
    private SeatService seatService = new SeatService();
    private RateService rateService = new RateService();
    private LoginService loginService = new LoginService();

    /**
     * 查询用户信息（封装UserService的方法）
     * @param userId 用户ID
     * @param currentUser 当前登录用户
     * @return 用户对象
     */
    public User queryUser(int userId, User currentUser) {
        return userService.getUserById(userId, currentUser);
    }

    /**
     * 查询用户消费记录（封装CostService的方法）
     * @param userId 用户ID
     * @param currentUser 当前登录用户
     * @return 消费记录列表
     */
    public List<CostRecord> queryUserCostRecords(int userId, User currentUser) {
        return costService.getCostRecordsByUserId(userId, currentUser);
    }

    /**
     * 查询空闲座位（封装SeatService的方法）
     * @param currentUser 当前登录用户
     * @return 空闲座位列表
     */
    public List<Seat> queryFreeSeats(User currentUser) {
        return seatService.getSeatsByStatus(0, currentUser);
    }

    /**
     * 查询所有费率（封装RateService的方法）
     * @param currentUser 当前登录用户
     * @return 费率列表
     */
    public List<Rate> queryAllRates(User currentUser) {
        return rateService.getAllRates(currentUser);
    }

    /**
     * 查询用户最后登录记录（封装LoginService的方法）
     * @param userId 用户ID
     * @param currentUser 当前登录用户
     * @return 登录记录对象
     */
    public LoginRecord queryLastLoginRecord(int userId, User currentUser) {
        return loginService.getLastLoginRecord(userId, currentUser);
    }
}