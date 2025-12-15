package dao;

import entity.User;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数据更新扩展类（独立于原有DAO，不影响基础功能）
 * 适配internet_cafe_system数据库，支持用户逻辑删除、过期上机记录删除
 */
public class UserDaoExtension {

    /**
     * 逻辑删除用户（仅标记is_deleted=1，不物理删除）
     * 加行级锁防止并发更新冲突
     * @param userId 用户ID
     * @return 操作结果
     */

    public int logicDeleteUser(int userId, User currentUser) throws SQLException {
        // 1. 权限校验：仅管理员可删除
        if (currentUser == null || currentUser.getUserType() != 1) {
            throw new SQLException("权限不足：仅管理员可执行删除");
        }

        // 2. 逻辑删除SQL：仅更新is_deleted字段为1（标记为已删除）
        String sql = "UPDATE user SET is_deleted = 1 WHERE user_id = ? AND is_deleted = 0";

        try (Connection conn = DBUtil.getConnection(currentUser);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            return ps.executeUpdate(); // 若用户存在且未删除，返回1；否则返回0
        }
    }


}