package service;

import dao.LoginRecordDao;
import dao.LoginRecordDaoImpl;
import dao.UserDao;
import dao.UserDaoImpl;
import entity.LoginRecord;
import entity.User;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 登录服务：处理用户登录逻辑、记录登录日志
 */
public class LoginService {
    // 注入DAO依赖
    private UserDao userDao = new UserDaoImpl();
    private LoginRecordDao loginRecordDao = new LoginRecordDaoImpl();
    private SeatService seatService = new SeatService(); // 新增座位服务依赖

    /**
     * 用户登录验证（使用根账号连接，仅用于验证身份）
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回用户对象，失败返回null
     */
    public User login(String username, String password) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        User user = null;
        try {
            // 关键：使用登录专用连接（根账号）
            conn = DBUtil.getLoginConnection();
            String sql = "SELECT user_id, user_name, password, balance, user_type FROM user WHERE user_name = ? AND password = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            rs = ps.executeQuery();
            if (rs.next()) {
                user = new User(
                        rs.getInt("user_id"),
                        rs.getString("user_name"),
                        rs.getString("password"),
                        rs.getDouble("balance"),
                        rs.getInt("user_type")
                );
            }
        } catch (SQLException e) {
            System.err.println("登录验证失败：" + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return user;
    }

    /**
     * 记录用户登录日志（需要传递当前用户获取对应权限连接）
     * @param currentUser 当前登录用户
     * @param seatId 占用的座位ID
     * @return 记录成功返回true，失败返回false
     */
    public boolean recordLogin(User currentUser, int seatId) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        // 新增校验：检查座位是否可用
        if (!seatService.occupySeat(seatId, currentUser.getUserId(), currentUser)) {
            System.err.println("座位占用失败，无法记录登录");
            return false;
        }
        // 创建登录记录对象
        LoginRecord record = new LoginRecord(currentUser.getUserId(), seatId);
        // 调用DAO层方法，传递currentUser
        int rows = loginRecordDao.addLoginRecord(record, currentUser);
        return rows > 0;
    }

    /**
     * 根据用户ID查询登录记录（用于查看历史登录）
     * @param userId 用户ID
     * @param currentUser 当前登录用户
     * @return 登录记录列表
     */
    public LoginRecord getLastLoginRecord(int userId, User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        // 这里简化为获取第一条记录，可根据需求调整为最新记录
        return loginRecordDao.findByUserId(userId, currentUser).stream().findFirst().orElse(null);
    }
}