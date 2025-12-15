package util;

import entity.User;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    // 数据库连接基础配置（固定）
    private static final String URL = "jdbc:mysql://localhost:3306/internet_cafe_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false";
    // 根账号（仅用于登录验证，后续操作不再使用）
    private static final String ROOT_USER = "root"; // 替换为你的MySQL根账号
    private static final String ROOT_PWD = "156266";   // 替换为你的MySQL根密码

    // 管理员数据库账号（全权限）
    private static final String ADMIN_DB_USER = "admin";

    private static final String ADMIN_DB_PWD = "123456";

    // 普通用户数据库账号（受限权限）
    private static final String NORMAL_DB_USER = "user";
    private static final String NORMAL_DB_PWD = "123456";

    /**
     * 新增：登录专用连接（使用根账号，仅用于验证用户身份）
     */
    public static Connection getLoginConnection() {
        return getConnection(ROOT_USER, ROOT_PWD);
    }

    /**
     * 新增：根据当前登录用户类型获取对应权限的连接
     * @param currentUser 当前登录的用户对象
     */
    public static Connection getConnection(User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException("当前用户不能为空");
        }
        // 管理员（user_type=1）使用管理员账号，普通用户（user_type=0）使用受限账号
        if (currentUser.getUserType() == 1) {
            return getConnection(ADMIN_DB_USER, ADMIN_DB_PWD);
        } else {
            return getConnection(NORMAL_DB_USER, NORMAL_DB_PWD);
        }
    }

    /**
     * 私有工具方法：统一创建连接
     */
    private static Connection getConnection(String username, String password) {
        Connection conn = null;
        try {
            // 加载MySQL驱动（MySQL 8.0+ 无需手动加载，但保留兼容）
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, username, password);
            // 显式设置事务隔离级别为读已提交
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
        } catch (ClassNotFoundException e) {
            System.err.println("【错误】MySQL驱动加载失败，请检查驱动包是否引入");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("【错误】数据库连接失败，请检查账号、密码或数据库地址");
            e.printStackTrace();
        }
        return conn;
    }

    /**
     * 关闭连接的工具方法（保留原有逻辑，新增关闭Statement、ResultSet）
     */
    public static void close(Connection conn, java.sql.PreparedStatement ps, java.sql.ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 重载：仅关闭连接
    public static void close(Connection conn) {
        close(conn, null, null);
    }
}