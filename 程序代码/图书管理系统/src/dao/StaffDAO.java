package dao;

import entity.Staff;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StaffDAO {

    // 新增员工
    public int addStaff(Staff s) {
        String sql = "INSERT INTO staff(username, name, role, phone, status) " +
                "VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, s.getUsername());
            ps.setString(2, s.getName());
            ps.setString(3, s.getRole());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getStatus());

            int n = ps.executeUpdate();
            if (n > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        s.setStaffId(rs.getInt(1));
                    }
                }
            }
            return n;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 修改员工信息
    public int updateStaff(Staff s) {
        String sql = "UPDATE staff SET username=?, name=?, role=?, phone=?, status=? " +
                "WHERE staff_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getUsername());
            ps.setString(2, s.getName());
            ps.setString(3, s.getRole());
            ps.setString(4, s.getPhone());
            ps.setString(5, s.getStatus());
            ps.setInt(6, s.getStaffId());

            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }


    public int disableStaff(int staffId) {
        String sql = "UPDATE staff SET status='disabled' WHERE staff_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, staffId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 启用员工
    public int enableStaff(int staffId) {
        String sql = "UPDATE staff SET status='active' WHERE staff_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, staffId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 查询所有员工
    public List<Staff> findAll() {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT staff_id, username, name, role, phone, status FROM staff";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Staff s = new Staff();
                s.setStaffId(rs.getInt("staff_id"));
                s.setUsername(rs.getString("username"));
                s.setName(rs.getString("name"));
                s.setRole(rs.getString("role"));
                s.setPhone(rs.getString("phone"));
                s.setStatus(rs.getString("status"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

}
