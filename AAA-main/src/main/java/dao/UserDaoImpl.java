package dao;

import entity.User;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户DAO实现类（已适配权限连接）
 */
public class UserDaoImpl implements UserDao {

    @Override
    public User findById(int userId, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        User user = null;
        try {
            // 【核心修改】区分初始登录和已登录场景
            if (currentUser == null) {
                // 初始登录：用登录专用根连接（DBUtil已提供该方法）
                conn = DBUtil.getLoginConnection();
            } else {
                // 已登录：用用户权限连接（原有逻辑不变）
                conn = DBUtil.getConnection(currentUser);
            }

            String sql = "SELECT user_id, user_name, password, balance, user_type FROM user WHERE user_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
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
            e.printStackTrace();
        } finally {
            // 关闭资源（原有逻辑不变）
            DBUtil.close(conn, ps, rs);
        }
        return user;
    }

    // 以下所有方法保持不变（它们仅在用户已登录后调用，currentUser不会为null）
    @Override
    public User findByUsername(String username, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        User user = null;
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "SELECT user_id, user_name, password, balance, user_type FROM user WHERE user_name = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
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
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return user;
    }

    @Override
    public int addUser(User user, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "INSERT INTO user (user_name, password, balance, user_type) VALUES (?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, user.getUserName());
            ps.setString(2, user.getPassword());
            ps.setDouble(3, user.getBalance());
            ps.setInt(4, user.getUserType());
            rows = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }

    @Override
    public int updateUser(User user, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            conn.setAutoCommit(false); // 关闭自动提交

            // 修正SQL：添加user_name字段的更新
            String sql = "UPDATE user " +
                    "SET user_name = ?, password = ?, balance = ?, user_type = ? " +
                    "WHERE user_id = ?"; // 必须包含要修改的所有字段

            ps = conn.prepareStatement(sql);
            // 按SQL顺序绑定参数（注意顺序要和SQL的?一致）
            ps.setString(1, user.getUserName()); // 新增：更新用户名
            ps.setString(2, user.getPassword());
            ps.setDouble(3, user.getBalance());
            ps.setInt(4, user.getUserType());
            ps.setInt(5, user.getUserId()); // WHERE条件：目标用户ID

            rows = ps.executeUpdate();
            conn.commit(); // 提交事务
        } catch (SQLException e) {
            rows = 0;
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }

    @Override
    public List<User> findAll(User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<User> userList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "SELECT user_id, user_name, password, balance, user_type FROM user";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("user_name"),
                        rs.getString("password"),
                        rs.getDouble("balance"),
                        rs.getInt("user_type")
                );
                userList.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return userList;
    }

    @Override
    public int updateBalance(int userId, double newBalance, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "UPDATE user SET balance = ? WHERE user_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setDouble(1, newBalance);
            ps.setInt(2, userId);
            rows = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }
}