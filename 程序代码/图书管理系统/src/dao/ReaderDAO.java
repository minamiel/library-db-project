package dao;

import entity.Reader;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReaderDAO {

    // 新增读者（注册）
    public int addReader(Reader r) {
        String sql = "INSERT INTO reader(name, gender, phone, id_card, register_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, r.getName());
            ps.setString(2, r.getGender());
            ps.setString(3, r.getPhone());
            ps.setString(4, r.getIdCard());
            ps.setDate(5, new java.sql.Date(r.getRegisterDate().getTime()));
            ps.setString(6, r.getStatus());

            int n = ps.executeUpdate();
            if (n > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        r.setReaderId(rs.getInt(1));
                    }
                }
            }
            return n;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 按手机号查询读者
    public Reader findByPhone(String phone) {
        String sql = "SELECT reader_id, name, gender, phone, id_card, register_date, status " +
                "FROM reader WHERE phone = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Reader r = new Reader();
                    r.setReaderId(rs.getInt("reader_id"));
                    r.setName(rs.getString("name"));
                    r.setGender(rs.getString("gender"));
                    r.setPhone(rs.getString("phone"));
                    r.setIdCard(rs.getString("id_card"));
                    r.setRegisterDate(rs.getDate("register_date"));
                    r.setStatus(rs.getString("status"));
                    return r;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 查询所有读者
    public List<Reader> findAll() {
        List<Reader> list = new ArrayList<>();
        String sql = "SELECT reader_id, name, gender, phone, id_card, register_date, status FROM reader";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Reader r = new Reader();
                r.setReaderId(rs.getInt("reader_id"));
                r.setName(rs.getString("name"));
                r.setGender(rs.getString("gender"));
                r.setPhone(rs.getString("phone"));
                r.setIdCard(rs.getString("id_card"));
                r.setRegisterDate(rs.getDate("register_date"));
                r.setStatus(rs.getString("status"));

                list.add(r);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

}
