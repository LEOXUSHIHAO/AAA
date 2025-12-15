package service;

import entity.User;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet; // 新增这行
import java.sql.SQLException; // 确保已导入SQLException

/**
 * 余额安全更新类（适配internet_cafe_system，防并发超扣、防负数）
 */
public class UserBalanceSafeUpdate {

    /**
     * 安全更新用户余额（CAS机制，避免并发覆盖）
     * @param userId 用户ID
     * @param newBalance 新余额（不能为负）
     * @param oldBalance 预期旧余额（用于校验）
     * @return 是否更新成功
     */
    public boolean safeUpdateBalance(int userId, double newBalance, double oldBalance, User currentUser) {
        if (newBalance < 0) {
            throw new IllegalArgumentException("余额不能为负数，当前传入：" + newBalance);
        }

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection(currentUser);
            // CAS更新：仅当旧余额匹配时才更新
            String sql = "UPDATE user SET balance = ? WHERE user_id = ? AND balance = ?";
            ps = conn.prepareStatement(sql);
            ps.setDouble(1, newBalance);
            ps.setInt(2, userId);
            ps.setDouble(3, oldBalance);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0; // 影响行数>0表示更新成功
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 充值（累加余额，防并发）
     * @param userId 用户ID
     * @param rechargeAmount 充值金额（正数）
     * @return 是否充值成功
     */
    public boolean recharge(int userId, double rechargeAmount,User currentUser) {
        if (rechargeAmount <= 0) {
            throw new IllegalArgumentException("充值金额必须大于0");
        }

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection(currentUser);
            conn.setAutoCommit(false);

            // 加行级锁查询当前余额
            String checkSql = "SELECT balance FROM user WHERE user_id = ? FOR UPDATE";
            ps = conn.prepareStatement(checkSql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double oldBalance = rs.getDouble("balance");
                double newBalance = oldBalance + rechargeAmount;

                // 更新余额
                String updateSql = "UPDATE user SET balance = ? WHERE user_id = ?";
                ps = conn.prepareStatement(updateSql);
                ps.setDouble(1, newBalance);
                ps.setInt(2, userId);
                int affectedRows = ps.executeUpdate();

                conn.commit();
                return affectedRows > 0;
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }
}