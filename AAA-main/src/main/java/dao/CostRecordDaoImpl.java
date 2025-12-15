package dao;

import entity.CostRecord;
import entity.User;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 消费记录DAO实现类（已适配权限连接）
 */
public class CostRecordDaoImpl implements CostRecordDao {

    @Override
    public CostRecord findById(int recordId, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        CostRecord record = null;
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "SELECT record_id, user_id, cost_amount, cost_time, seat_id " +
                    "FROM cost_record " +
                    "WHERE user_id = ? " + // 关键：添加?占位符
                    "ORDER BY cost_time DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, recordId);
            rs = ps.executeQuery();
            if (rs.next()) {
                record = new CostRecord(
                        rs.getInt("record_id"),
                        rs.getInt("user_id"),
                        rs.getDouble("cost_amount"),
                        rs.getTimestamp("cost_time"),
                        rs.getInt("seat_id")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return record;
    }

    @Override
    public List<CostRecord> findByUserId(int userId, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CostRecord> recordList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "SELECT record_id, user_id, cost_amount, cost_time, seat_id " +
                    "FROM cost_record " +
                    "WHERE user_id = ? " + // 关键：添加?占位符
                    "ORDER BY cost_time DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                CostRecord record = new CostRecord(
                        rs.getInt("record_id"),
                        rs.getInt("user_id"),
                        rs.getDouble("cost_amount"),
                        rs.getTimestamp("cost_time"),
                        rs.getInt("seat_id")
                );
                recordList.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return recordList;
    }

    // src/main/java/dao/CostRecordDaoImpl.java
    @Override
    public int findMaxRecordId(User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int maxId = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "SELECT MAX(record_id) AS max_id FROM cost_record";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                maxId = rs.getInt("max_id"); // 若表为空，返回0
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return maxId;
    }

    // 修改addCostRecord方法的SQL，加入record_id字段
    @Override
    public int addCostRecord(CostRecord record, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            // 新增record_id字段的插入逻辑
            String sql = "INSERT INTO cost_record (record_id, user_id, cost_amount, cost_time, seat_id) VALUES (?, ?, ?, NOW(), ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, record.getRecordId()); // 传入代码生成的唯一ID
            ps.setInt(2, record.getUserId());
            ps.setDouble(3, record.getCostAmount());
            ps.setInt(4, record.getSeatId());
            rows = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }

    @Override
    public List<CostRecord> findAll(User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CostRecord> recordList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "SELECT record_id, user_id, cost_amount, cost_time, seat_id " +
                    "FROM cost_record " +
                    "ORDER BY cost_time DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                CostRecord record = new CostRecord(
                        rs.getInt("record_id"),
                        rs.getInt("user_id"),
                        rs.getDouble("cost_amount"),
                        rs.getTimestamp("cost_time"),
                        rs.getInt("seat_id")
                );
                recordList.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return recordList;
    }
}
