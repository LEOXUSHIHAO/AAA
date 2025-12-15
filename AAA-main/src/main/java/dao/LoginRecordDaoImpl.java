package dao;

import entity.LoginRecord;
import entity.User;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 登录记录DAO实现类（已适配权限连接）
 */
public class LoginRecordDaoImpl implements LoginRecordDao {

    @Override
    public LoginRecord findById(int recordId, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        LoginRecord record = null;
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "SELECT record_id, user_id, login_time, logout_time, seat_id FROM login_record WHERE record_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, recordId);
            rs = ps.executeQuery();
            if (rs.next()) {
                record = new LoginRecord(
                        rs.getInt("record_id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("login_time"),
                        rs.getTimestamp("logout_time"),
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
    public List<LoginRecord> findByUserId(int userId, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<LoginRecord> recordList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "SELECT record_id, user_id, login_time, logout_time, seat_id FROM login_record WHERE user_id = ? ORDER BY login_time DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                LoginRecord record = new LoginRecord(
                        rs.getInt("record_id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("login_time"),
                        rs.getTimestamp("logout_time"),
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

    @Override
    public int addLoginRecord(LoginRecord record, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "INSERT INTO login_record (user_id, login_time, logout_time, seat_id) VALUES (?, NOW(), NULL, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, record.getUserId());
            ps.setInt(2, record.getSeatId());
            rows = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }

    @Override
    public int updateLogoutTime(int recordId, Date logoutTime, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "UPDATE login_record SET logout_time = ? WHERE record_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setTimestamp(1, new Timestamp(logoutTime.getTime()));
            ps.setInt(2, recordId);
            rows = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }

    @Override
    public List<LoginRecord> findAll(User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<LoginRecord> recordList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection(currentUser);
            String sql = "SELECT record_id, user_id, login_time, logout_time, seat_id FROM login_record ORDER BY login_time DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                LoginRecord record = new LoginRecord(
                        rs.getInt("record_id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("login_time"),
                        rs.getTimestamp("logout_time"),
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