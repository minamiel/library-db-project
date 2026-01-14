package ui.staff;

import dao.ReservationDAO;
import entity.Reservation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReservationManagePanel extends JPanel {

    private JTextField tfReaderId;
    private JTextField tfBookId;
    private JComboBox<String> cbStatus;

    private JTable tableReservation;
    private DefaultTableModel modelReservation;

    private ReservationDAO reservationDAO = new ReservationDAO();

    public ReservationManagePanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 顶部查询条件
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("读者ID:"));
        tfReaderId = new JTextField(6);
        topPanel.add(tfReaderId);

        topPanel.add(new JLabel("图书ID:"));
        tfBookId = new JTextField(6);
        topPanel.add(tfBookId);

        topPanel.add(new JLabel("状态:"));
        cbStatus = new JComboBox<>(new String[]{"全部", "active", "finished", "cancelled"});
        topPanel.add(cbStatus);

        JButton btnSearch = new JButton("查询预约");
        topPanel.add(btnSearch);

        add(topPanel, BorderLayout.NORTH);

        // 中间：预约列表
        modelReservation = new DefaultTableModel(
                new Object[]{"预约ID", "读者ID", "图书ID", "预约时间", "状态"}, 0
        );
        tableReservation = new JTable(modelReservation);
        JScrollPane scrollPane = new JScrollPane(tableReservation);
        scrollPane.setBorder(BorderFactory.createTitledBorder("预约记录"));
        add(scrollPane, BorderLayout.CENTER);

        // 底部：处理按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnFinish = new JButton("标记为已处理");
        JButton btnCancel = new JButton("取消预约");
        bottomPanel.add(btnFinish);
        bottomPanel.add(btnCancel);
        add(bottomPanel, BorderLayout.SOUTH);

        // 事件绑定
        btnSearch.addActionListener(e -> searchReservation());
        btnFinish.addActionListener(e -> updateStatus("finished"));
        btnCancel.addActionListener(e -> updateStatus("cancelled"));
    }

    // 查询预约列表
    private void searchReservation() {
        String readerIdStr = tfReaderId.getText().trim();
        String bookIdStr = tfBookId.getText().trim();
        String statusSel = (String) cbStatus.getSelectedItem();

        // 简化实现：先取全部 active，然后在内存里过滤；如果你愿意可以写 SQL 按条件查
        List<Reservation> all = reservationDAO.findActiveAll(); // 这里只查 active 的

        modelReservation.setRowCount(0);
        for (Reservation r : all) {
            // 读者ID过滤
            if (!readerIdStr.isEmpty()) {
                try {
                    int rid = Integer.parseInt(readerIdStr);
                    if (r.getReaderId() != rid) continue;
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "读者ID必须是整数");
                    return;
                }
            }
            // 图书ID过滤
            if (!bookIdStr.isEmpty()) {
                try {
                    int bid = Integer.parseInt(bookIdStr);
                    if (r.getBookId() != bid) continue;
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "图书ID必须是整数");
                    return;
                }
            }

            // 状态过滤：这里 findActiveAll 已经只查 active，这个 statusSel 目前没太大作用
            // 如果以后改用 findByCondition，就可以在 SQL 层面处理

            modelReservation.addRow(new Object[]{
                    r.getReservationId(),
                    r.getReaderId(),
                    r.getBookId(),
                    r.getReservationDate(),
                    r.getStatus()
            });
        }
    }

    // 将选中预约的状态更新为 finished / cancelled
    private void updateStatus(String newStatus) {
        int row = tableReservation.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条预约记录");
            return;
        }

        int reservationId = (int) modelReservation.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "确定要将预约ID " + reservationId + " 标记为 " + newStatus + " 吗？",
                "确认",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        int n = reservationDAO.updateStatus(reservationId, newStatus);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "更新成功");
            searchReservation();
        } else {
            JOptionPane.showMessageDialog(this, "更新失败，请检查数据库");
        }
    }
}
