package dao;

import entity.FineRecord;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FineRecordDAO {

    // 新增罚款记录
    public int addFine(FineRecord fr) {
        String sql = "INSERT INTO fine_record(borrow_id, reader_id, amount, created_time, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, fr.getBorrowId());
            ps.setInt(2, fr.getReaderId());
            ps.setDouble(3, fr.getAmount());
            ps.setTimestamp(4, new Timestamp(fr.getCreatedTime().getTime()));
            ps.setString(5, fr.getStatus());

            int n = ps.executeUpdate();

            if (n > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        fr.setFineId(rs.getInt(1));
                    }
                }
            }

            return n;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // 查询某个读者未缴的罚款
    public List<FineRecord> findUnpaidByReader(int readerId) {
        List<FineRecord> list = new ArrayList<>();
        String sql = "SELECT fine_id, borrow_id, reader_id, amount, created_time, status " +
                "FROM fine_record WHERE reader_id = ? AND status = 'unpaid'";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, readerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FineRecord fr = new FineRecord();
                    fr.setFineId(rs.getInt("fine_id"));
                    fr.setBorrowId(rs.getInt("borrow_id"));
                    fr.setReaderId(rs.getInt("reader_id"));
                    fr.setAmount(rs.getDouble("amount"));
                    fr.setCreatedTime(rs.getTimestamp("created_time"));
                    fr.setStatus(rs.getString("status"));
                    list.add(fr);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // 标记罚款为已缴
    public int markAsPaid(int fineId) {
        String sql = "UPDATE fine_record SET status = 'paid' WHERE fine_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, fineId);
            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}
