package dao;

import entity.Rate;
import entity.User;
import java.util.List;

/**
 * 费率DAO接口
 */
public interface RateDao {
    /**
     * 根据费率ID查询费率
     * @param rateId 费率ID
     * @param currentUser 当前登录用户
     * @return 费率对象
     */
    Rate findById(int rateId, User currentUser);

    /**
     * 根据座位类型查询费率
     * @param seatType 座位类型
     * @param currentUser 当前登录用户
     * @return 费率对象
     */
    Rate findBySeatType(int seatType, User currentUser);

    /**
     * 添加费率（管理员权限）
     * @param rate 费率对象
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int addRate(Rate rate, User currentUser);

    /**
     * 更新费率（管理员权限）
     * @param rate 费率对象
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int updateRate(Rate rate, User currentUser);

    /**
     * 查询所有费率
     * @param currentUser 当前登录用户
     * @return 费率列表
     */
    List<Rate> findAll(User currentUser);
}