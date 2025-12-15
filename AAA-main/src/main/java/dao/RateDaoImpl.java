package dao;

import entity.Rate;
import entity.User;
import util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 费率DAO实现类（已适配实际表结构，移除rate_type字段）
 */
public class RateDaoImpl implements RateDao {

    @Override
    public Rate findById(int rateId, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Rate rate = null;
        try {
            conn = DBUtil.getConnection(currentUser);
            // 移除rate_type字段，保留实际存在的字段
            String sql = "SELECT rate_id, hourly_rate, seat_type, update_time FROM rate_info WHERE rate_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, rateId);
            rs = ps.executeQuery();
            if (rs.next()) {
                rate = new Rate(
                        rs.getInt("rate_id"),
                        rs.getDouble("hourly_rate"),
                        // 数据库seat_type是VARCHAR，用getString读取
                        rs.getString("seat_type")
                        // 移除rate_type参数
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return rate;
    }

    @Override
    public Rate findBySeatType(int seatType, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Rate rate = null;
        try {
            conn = DBUtil.getConnection(currentUser);
            // 移除rate_type字段，查询条件仅保留seat_type
            String sql = "SELECT rate_id, hourly_rate, seat_type, update_time FROM rate_info WHERE seat_type = ?";
            ps = conn.prepareStatement(sql);
            // 注意：数据库seat_type是VARCHAR，需将int转为String（关键修正）
            ps.setString(1, String.valueOf(seatType));
            rs = ps.executeQuery();
            if (rs.next()) {
                rate = new Rate(
                        rs.getInt("rate_id"),
                        rs.getDouble("hourly_rate"),
                        rs.getString("seat_type")
                        // 移除rate_type参数
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return rate;
    }

    @Override
    public int addRate(Rate rate, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            // 移除rate_type，新增update_time字段（数据库有该字段）
            String sql = "INSERT INTO rate (hourly_rate, seat_type, update_time) VALUES (?, ?, NOW())";
            ps = conn.prepareStatement(sql);
            ps.setDouble(1, rate.getHourlyRate());
            // 数据库seat_type是VARCHAR，用setString传入
            ps.setString(2, rate.getSeatType());
            rows = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }

    @Override
    public int updateRate(Rate rate, User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        int rows = 0;
        try {
            conn = DBUtil.getConnection(currentUser);
            // 移除rate_type，更新时同步更新update_time
            String sql = "UPDATE rate SET hourly_rate = ?, seat_type = ?, update_time = NOW() WHERE rate_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setDouble(1, rate.getHourlyRate());
            ps.setString(2, rate.getSeatType());
            ps.setInt(3, rate.getRateId());
            rows = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, null);
        }
        return rows;
    }

    @Override
    public List<Rate> findAll(User currentUser) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Rate> rateList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection(currentUser);
            // 移除rate_type字段
            String sql = "SELECT rate_id, hourly_rate, seat_type, update_time FROM rate_info";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Rate rate = new Rate(
                        rs.getInt("rate_id"),
                        rs.getDouble("hourly_rate"),
                        rs.getString("seat_type")
                        // 移除rate_type参数
                );
                rateList.add(rate);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return rateList;
    }
}