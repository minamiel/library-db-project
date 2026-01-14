package dao;

import entity.Book;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    // 查询所有图书
    public List<Book> findAll() {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT book_id, title, author, publisher, publish_year, " +
                "isbn, price, category_id " +
                "FROM book";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Book b = new Book();
                b.setBookId(rs.getInt("book_id"));
                b.setTitle(rs.getString("title"));
                b.setAuthor(rs.getString("author"));
                b.setPublisher(rs.getString("publisher"));
                int py = rs.getInt("publish_year");
                if (rs.wasNull()) {
                    b.setPublishYear(null);
                } else {
                    b.setPublishYear(py);
                }
                b.setIsbn(rs.getString("isbn"));

                double price = rs.getDouble("price");
                if (rs.wasNull()) {
                    b.setPrice(null);
                } else {
                    b.setPrice(price);
                }

                int cid = rs.getInt("category_id");
                if (rs.wasNull()) {
                    b.setCategoryId(null);
                } else {
                    b.setCategoryId(cid);
                }

                list.add(b);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // 新增图书
    public int addBook(Book b) {
        String sql = "INSERT INTO book(title, author, publisher, publish_year, " +
                "isbn, price, category_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getPublisher());

            if (b.getPublishYear() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, b.getPublishYear());
            }

            ps.setString(5, b.getIsbn());

            if (b.getPrice() == null) {
                ps.setNull(6, Types.DECIMAL);
            } else {
                ps.setDouble(6, b.getPrice());
            }

            if (b.getCategoryId() == null) {
                ps.setNull(7, Types.INTEGER);
            } else {
                ps.setInt(7, b.getCategoryId());
            }

            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    // 一个用于读者查找图书的搜索方法（按关键字模糊匹配）
    public List<Book> searchBooks(String keyword) {
        List<Book> list = new ArrayList<>();
        String like = "%" + keyword + "%";

        String sql = "SELECT book_id, title, author, publisher, publish_year, isbn, price, category_id " +
                "FROM book " +
                "WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ? OR CAST(book_id AS CHAR) LIKE ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Book b = new Book();
                    b.setBookId(rs.getInt("book_id"));
                    b.setTitle(rs.getString("title"));
                    b.setAuthor(rs.getString("author"));
                    b.setPublisher(rs.getString("publisher"));
                    b.setPublishYear(rs.getInt("publish_year"));
                    b.setIsbn(rs.getString("isbn"));
                    b.setPrice(rs.getDouble("price"));
                    b.setCategoryId(rs.getInt("category_id"));
                    list.add(b);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

}
