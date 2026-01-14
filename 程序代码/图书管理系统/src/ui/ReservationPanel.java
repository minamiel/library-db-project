package ui;

import dao.ReservationDAO;
import entity.Reservation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;
import java.util.List;

public class ReservationPanel extends JPanel {

    private JTextField tfReaderId;
    private JTextField tfBookId;
    private JTable tableReservation;
    private DefaultTableModel modelReservation;

    private ReservationDAO reservationDAO = new ReservationDAO();

    public ReservationPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 顶部：输入读者ID、图书ID
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("读者ID:"));
        tfReaderId = new JTextField(6);
        topPanel.add(tfReaderId);

        topPanel.add(new JLabel("图书ID:"));
        tfBookId = new JTextField(6);
        topPanel.add(tfBookId);

        JButton btnReserve = new JButton("添加预约");
        topPanel.add(btnReserve);

        JButton btnLoad = new JButton("加载该读者预约");
        topPanel.add(btnLoad);

        add(topPanel, BorderLayout.NORTH);

        // 中间：预约列表
        modelReservation = new DefaultTableModel(
                new Object[]{"预约ID", "读者ID", "图书ID", "预约时间", "状态"}, 0
        );
        tableReservation = new JTable(modelReservation);
        JScrollPane scrollPane = new JScrollPane(tableReservation);
        scrollPane.setBorder(BorderFactory.createTitledBorder("预约记录"));
        add(scrollPane, BorderLayout.CENTER);

        // 事件绑定
        btnReserve.addActionListener(e -> doReserve());
        btnLoad.addActionListener(e -> loadReservations());
    }

    // 添加预约
    private void doReserve() {
        String readerIdStr = tfReaderId.getText().trim();
        String bookIdStr = tfBookId.getText().trim();
        if (readerIdStr.isEmpty() || bookIdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写读者ID和图书ID");
            return;
        }
        int readerId, bookId;
        try {
            readerId = Integer.parseInt(readerIdStr);
            bookId = Integer.parseInt(bookIdStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "读者ID和图书ID必须是整数");
            return;
        }

        Reservation r = new Reservation();
        r.setReaderId(readerId);
        r.setBookId(bookId);
        r.setReservationDate(new Date());
        r.setStatus("active");

        int n = reservationDAO.addReservation(r);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "预约成功！预约ID = " + r.getReservationId());
            loadReservations();
        } else {
            JOptionPane.showMessageDialog(this, "预约失败，请检查输入和数据库");
        }
    }

    // 加载某读者所有预约
    private void loadReservations() {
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

        List<Reservation> list = reservationDAO.findByReaderId(readerId);
        modelReservation.setRowCount(0);
        for (Reservation r : list) {
            modelReservation.addRow(new Object[]{
                    r.getReservationId(),
                    r.getReaderId(),
                    r.getBookId(),
                    r.getReservationDate(),
                    r.getStatus()
            });
        }
    }
}
