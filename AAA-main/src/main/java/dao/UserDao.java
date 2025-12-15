package dao;

import entity.User;
import java.util.List;

/**
 * 用户DAO接口
 */
public interface UserDao {
    /**
     * 根据用户ID查询用户
     * @param userId 用户ID
     * @param currentUser 当前登录用户（用于获取权限连接）
     * @return 用户对象
     */
    User findById(int userId, User currentUser);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @param currentUser 当前登录用户
     * @return 用户对象
     */
    User findByUsername(String username, User currentUser);

    /**
     * 添加用户
     * @param user 用户对象
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int addUser(User user, User currentUser);

    /**
     * 更新用户信息
     * @param user 用户对象
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int updateUser(User user, User currentUser);

    /**
     * 查询所有用户
     * @param currentUser 当前登录用户
     * @return 用户列表
     */
    List<User> findAll(User currentUser);

    /**
     * 更新用户余额
     * @param userId 用户ID
     * @param newBalance 新余额
     * @param currentUser 当前登录用户
     * @return 受影响的行数
     */
    int updateBalance(int userId, double newBalance, User currentUser);
}