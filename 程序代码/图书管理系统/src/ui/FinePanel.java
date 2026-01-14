package ui;

import dao.FineRecordDAO;
import entity.FineRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FinePanel extends JPanel {

    private JTextField tfReaderId;
    private JTable tableFine;
    private DefaultTableModel modelFine;

    private FineRecordDAO fineRecordDAO = new FineRecordDAO();

    public FinePanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 顶部：读者ID + 按钮
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("读者ID:"));
        tfReaderId = new JTextField(8);
        topPanel.add(tfReaderId);

        JButton btnLoad = new JButton("加载未缴罚款");
        topPanel.add(btnLoad);

        add(topPanel, BorderLayout.NORTH);

        // 中间：罚款列表
        modelFine = new DefaultTableModel(
                new Object[]{"罚款ID", "借阅ID", "读者ID", "金额", "创建时间", "状态"}, 0
        );
        tableFine = new JTable(modelFine);
        JScrollPane scrollPane = new JScrollPane(tableFine);
        scrollPane.setBorder(BorderFactory.createTitledBorder("未缴罚款列表"));
        add(scrollPane, BorderLayout.CENTER);

        // 底部：缴费按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnPay = new JButton("标记为已缴");
        bottomPanel.add(btnPay);
        add(bottomPanel, BorderLayout.SOUTH);

        // 事件
        btnLoad.addActionListener(e -> loadFines());
        btnPay.addActionListener(e -> markAsPaid());
    }

    // 加载某读者未缴罚款记录
    private void loadFines() {
        String readerIdStr = tfReaderId.getText().trim();
        if (readerIdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先输入读者ID");
            return;
        }
        int readerId;
        try {
            readerId = Integer.parseInt(readerIdStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "读者ID必须是整数");
            return;
        }

        List<FineRecord> list = fineRecordDAO.findUnpaidByReader(readerId);
        modelFine.setRowCount(0);
        for (FineRecord fr : list) {
            modelFine.addRow(new Object[]{
                    fr.getFineId(),
                    fr.getBorrowId(),
                    fr.getReaderId(),
                    fr.getAmount(),
                    fr.getCreatedTime(),
                    fr.getStatus()
            });
        }
    }

    // 将选中的罚款标记为已缴
    private void markAsPaid() {
        int row = tableFine.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先在表格中选择一条罚款记录");
            return;
        }

        int fineId = (int) modelFine.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "确定要将罚款ID " + fineId + " 标记为已缴吗？",
                "确认",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int n = fineRecordDAO.markAsPaid(fineId);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "操作成功，已标记为已缴");
            // 重新加载当前读者的罚款
            loadFines();
        } else {
            JOptionPane.showMessageDialog(this, "操作失败，请检查数据库");
        }
    }
}
