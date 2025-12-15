package service;

import dao.UserDao;
import dao.UserDaoImpl;
import entity.User;

import java.util.List;

/**
 * 用户服务：处理用户信息的查询、新增、更新、余额修改等逻辑
 */
public class UserService {
    private UserDao userDao = new UserDaoImpl();

    /**
     * 根据用户ID查询用户信息
     * @param userId 用户ID
     * @param currentUser 当前登录用户（传递到DAO层）
     * @return 用户对象
     * 【修改】允许初始登录时currentUser为null（特殊场景）
     */
    public User getUserById(int userId, User currentUser) {
        // 注释掉初始登录时的非空校验（仅针对此方法）
        // 原因：初始登录时还没有currentUser，需要查询用户进行验证
        // if (currentUser == null) {
        //     throw new IllegalArgumentException("当前用户不能为空");
        // }
        return userDao.findById(userId, currentUser);
    }

    /**
     * 根据用户名查询用户信息
     * @param username 用户名
     * @param currentUser 当前登录用户
     * @return 用户对象
     * 【保持不变】此方法不用于初始登录，必须校验非空
     */
    public User getUserByUsername(String username, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return userDao.findByUsername(username, currentUser);
    }

    /**
     * 新增用户（仅管理员可操作）
     * @param user 新用户对象
     * @param currentUser 当前登录用户（管理员）
     * @return 新增成功返回true，失败返回false
     * 【保持不变】注册必须登录后才能操作，校验非空
     */
    public boolean addUser(User user, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        // 验证是否为管理员
        if (currentUser.getUserType() != 1) {
            System.err.println("无权限：仅管理员可新增用户");
            return false;
        }
        int rows = userDao.addUser(user, currentUser);
        return rows > 0;
    }

    /**
     * 更新用户信息（如密码、用户类型）
     * @param user 用户对象
     * @param currentUser 当前登录用户
     * @return 更新成功返回true，失败返回false
     * 【保持不变】更新必须登录后操作，校验非空
     */
    public boolean updateUser(User user, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        int rows = userDao.updateUser(user, currentUser);
        return rows > 0;
    }

    /**
     * 更新用户余额（消费/充值）
     * @param userId 用户ID
     * @param newBalance 新余额
     * @param currentUser 当前登录用户
     * @return 更新成功返回true，失败返回false
     * 【保持不变】余额操作必须登录后执行，校验非空
     */
    public boolean updateUserBalance(int userId, double newBalance, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        // 验证余额是否非负
        if (newBalance < 0) {
            System.err.println("余额不能为负数");
            return false;
        }
        int rows = userDao.updateBalance(userId, newBalance, currentUser);
        return rows > 0;
    }

    /**
     * 查询所有用户（仅管理员可操作）
     * @param currentUser 当前登录用户
     * @return 用户列表
     * 【保持不变】查询所有用户必须登录，校验非空
     */
    public List<User> getAllUsers(User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        return userDao.findAll(currentUser);
    }
}