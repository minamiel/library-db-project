package dao;

import entity.BookCopy;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookCopyDAO {

    // 按书ID查询可借的副本（status = 'available'）
    public List<BookCopy> findAvailableByBookId(int bookId) {
        List<BookCopy> list = new ArrayList<>();
        String sql = "SELECT copy_id, book_id, location, status FROM book_copy " +
                "WHERE book_id = ? AND status = 'available'";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookCopy c = new BookCopy();
                    c.setCopyId(rs.getInt("copy_id"));
                    c.setBookId(rs.getInt("book_id"));
                    c.setLocation(rs.getString("location"));
                    c.setStatus(rs.getString("status"));
                    list.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // 更新副本状态：例如 'available' 或 'borrowed'
    public int updateStatus(int copyId, String status) {
        String sql = "UPDATE book_copy SET status = ? WHERE copy_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, copyId);
            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    // 统计某本书当前可借副本数量
    public int countAvailableByBookId(int bookId) {
        String sql = "SELECT COUNT(*) AS cnt FROM book_copy WHERE book_id = ? AND status = 'available'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cnt");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 获取该书某一个典型的馆藏位置（比如第一个副本的 location）
    public String findOneLocationByBookId(int bookId) {
        String sql = "SELECT location FROM book_copy WHERE book_id = ? LIMIT 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("location");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

}
