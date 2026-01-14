package dao;

import entity.Reservation;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReservationDAO {

    // 新增预约
    public int addReservation(Reservation r) {
        String sql = "INSERT INTO reservation(reader_id, book_id, reservation_date, status) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, r.getReaderId());
            ps.setInt(2, r.getBookId());
            ps.setTimestamp(3, new Timestamp(r.getReservationDate().getTime()));
            ps.setString(4, r.getStatus()); // e.g. 'active'

            int n = ps.executeUpdate();
            if (n > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        r.setReservationId(rs.getInt(1));
                    }
                }
            }
            return n;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 查询某读者的所有预约
    public List<Reservation> findByReaderId(int readerId) {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT reservation_id, reader_id, book_id, reservation_date, status " +
                "FROM reservation WHERE reader_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, readerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservation r = new Reservation();
                    r.setReservationId(rs.getInt("reservation_id"));
                    r.setReaderId(rs.getInt("reader_id"));
                    r.setBookId(rs.getInt("book_id"));
                    r.setReservationDate(rs.getTimestamp("reservation_date"));
                    r.setStatus(rs.getString("status"));
                    list.add(r);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 更新预约状态
    public int updateStatus(int reservationId, String status) {
        String sql = "UPDATE reservation SET status = ? WHERE reservation_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, reservationId);
            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    // 查询某读者对某本书是否已有有效预约
    public boolean existsActiveReservation(int readerId, int bookId) {
        String sql = "SELECT COUNT(*) FROM reservation " +
                "WHERE reader_id = ? AND book_id = ? AND status = 'active'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, readerId);
            ps.setInt(2, bookId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    // 查询所有未完成的（active）预约
    public List<Reservation> findActiveAll() {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT reservation_id, reader_id, book_id, reservation_date, status " +
                "FROM reservation WHERE status = 'active' ORDER BY reservation_date";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Reservation r = new Reservation();
                r.setReservationId(rs.getInt("reservation_id"));
                r.setReaderId(rs.getInt("reader_id"));
                r.setBookId(rs.getInt("book_id"));
                r.setReservationDate(rs.getTimestamp("reservation_date"));
                r.setStatus(rs.getString("status"));
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


}
