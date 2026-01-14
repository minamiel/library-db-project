package dao;

import entity.BorrowRecord;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BorrowRecordDAO {

    // 新增借阅记录
    public int addBorrowRecord(BorrowRecord br) {
        String sql = "INSERT INTO borrow_record(reader_id, copy_id, borrow_date, due_date, return_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, br.getReaderId());
            ps.setInt(2, br.getCopyId());
            ps.setDate(3, new java.sql.Date(br.getBorrowDate().getTime()));
            ps.setDate(4, new java.sql.Date(br.getDueDate().getTime()));

            if (br.getReturnDate() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, new java.sql.Date(br.getReturnDate().getTime()));
            }

            ps.setString(6, br.getStatus()); // 'borrowed'

            int n = ps.executeUpdate();

            if (n > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        br.setBorrowId(id);
                    }
                }
            }

            return n;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // 查询某个读者当前未归还的借阅
    public List<BorrowRecord> findUnreturnedByReader(int readerId) {
        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT borrow_id, reader_id, copy_id, borrow_date, due_date, return_date, status " +
                "FROM borrow_record " +
                "WHERE reader_id = ? AND status = 'borrowed'";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, readerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BorrowRecord br = new BorrowRecord();
                    br.setBorrowId(rs.getInt("borrow_id"));
                    br.setReaderId(rs.getInt("reader_id"));
                    br.setCopyId(rs.getInt("copy_id"));
                    br.setBorrowDate(rs.getDate("borrow_date"));
                    br.setDueDate(rs.getDate("due_date"));
                    br.setReturnDate(rs.getDate("return_date"));
                    br.setStatus(rs.getString("status"));
                    list.add(br);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // 还书：更新借阅记录的归还日期和状态为 'returned'
    public int returnBook(int borrowId, Date returnDate) {
        String sql = "UPDATE borrow_record " +
                "SET return_date = ?, status = 'returned' " +
                "WHERE borrow_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, new java.sql.Date(returnDate.getTime()));
            ps.setInt(2, borrowId);

            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // 按 ID 查借阅记录
    public BorrowRecord findById(int borrowId) {
        String sql = "SELECT borrow_id, reader_id, copy_id, borrow_date, due_date, return_date, status " +
                "FROM borrow_record WHERE borrow_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, borrowId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BorrowRecord br = new BorrowRecord();
                    br.setBorrowId(rs.getInt("borrow_id"));
                    br.setReaderId(rs.getInt("reader_id"));
                    br.setCopyId(rs.getInt("copy_id"));
                    br.setBorrowDate(rs.getDate("borrow_date"));
                    br.setDueDate(rs.getDate("due_date"));
                    br.setReturnDate(rs.getDate("return_date"));
                    br.setStatus(rs.getString("status"));
                    return br;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
