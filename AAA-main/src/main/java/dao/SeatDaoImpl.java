package dao;

import entity.Seat;
import entity.User;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SeatDaoImpl implements SeatDao {

    @Override
    public Seat findById(int seatId, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Seat seat = null;
        try {
            conn = DBUtil.getConnection(currentUser);
            // 【修改】新增查询user_id字段，关联座位与用户
            String sql = "SELECT seat_id, seat_num, seat_type, seat_status, user_id FROM seat WHERE seat_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, seatId);
            rs = ps.executeQuery();
            if (rs.next()) {
                seat = new Seat(
                        rs.getInt("seat_id"),
                        rs.getString("seat_num"),
                        rs.getInt("seat_type"),
                        rs.getInt("seat_status"),
                        rs.getInt("user_id") // 【修改】读取座位关联的用户ID（原代码为固定0）
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return seat;
    }

    @Override
    public List<Seat> findByStatus(int status, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Seat> seatList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection(currentUser);
            // 【修改】新增查询user_id字段
            String sql = "SELECT seat_id, seat_num, seat_type, seat_status, user_id FROM seat WHERE seat_status = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            rs = ps.executeQuery();
            while (rs.next()) {
                Seat seat = new Seat(
                        rs.getInt("seat_id"),
                        rs.getString("seat_num"),
                        rs.getInt("seat_type"),
                        rs.getInt("seat_status"),
                        rs.getInt("user_id") // 【修改】读取座位关联的用户ID（原代码为固定0）
                );
                seatList.add(seat);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return seatList;
    }

    @Override
    public int addSeat(Seat seat, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            // 【修改】新增user_id字段，默认0（空闲状态无用户）
            String sql = "INSERT INTO seat (seat_num, seat_type, seat_status, user_id) VALUES (?, ?, ?, 0)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, seat.getSeatNumber());
            ps.setInt(2, seat.getSeatType());
            ps.setInt(3, seat.getStatus());
            rows = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }

    @Override
    public int updateSeatStatus(int seatId, int status, int userId, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            // 【修改】新增更新user_id字段，关联/解除用户与座位
            String sql = "UPDATE seat SET seat_status = ?, user_id = ? WHERE seat_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, userId); // 【新增】占用时设为用户ID，释放时设为0
            ps.setInt(3, seatId);
            rows = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }

    @Override
    public List<Seat> findAll(User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Seat> seatList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection(currentUser);
            // 【修改】新增查询user_id字段
            String sql = "SELECT seat_id, seat_num, seat_type, seat_status, user_id FROM seat";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Seat seat = new Seat(
                        rs.getInt("seat_id"),
                        rs.getString("seat_num"),
                        rs.getInt("seat_type"),
                        rs.getInt("seat_status"),
                        rs.getInt("user_id") // 【修改】读取座位关联的用户ID（原代码为固定0）
                );
                seatList.add(seat);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return seatList;
    }
}