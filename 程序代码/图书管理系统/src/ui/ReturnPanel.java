package ui;

import dao.BorrowRecordDAO;
import dao.BookCopyDAO;
import dao.FineRecordDAO;
import entity.BorrowRecord;
import entity.FineRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;
import java.util.List;

public class ReturnPanel extends JPanel {

    private JTextField tfReaderId;
    private JTable tableBorrow;
    private DefaultTableModel modelBorrow;

    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();
    private BookCopyDAO bookCopyDAO = new BookCopyDAO();
    private FineRecordDAO fineRecordDAO = new FineRecordDAO();

    // 每逾期 1 天罚 1 元
    private static final double FINE_PER_DAY = 1.0;

    public ReturnPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 顶部：读者ID + 按钮
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("读者ID:"));
        tfReaderId = new JTextField(8);
        topPanel.add(tfReaderId);

        JButton btnLoad = new JButton("加载该读者当前借阅");
        topPanel.add(btnLoad);

        add(topPanel, BorderLayout.NORTH);

        // 中间：显示借阅记录的表格
        modelBorrow = new DefaultTableModel(
                new Object[]{"借阅ID", "副本ID", "借出日期", "应还日期", "状态"}, 0
        );
        tableBorrow = new JTable(modelBorrow);
        JScrollPane scrollPane = new JScrollPane(tableBorrow);
        scrollPane.setBorder(BorderFactory.createTitledBorder("当前未归还的借阅记录"));
        add(scrollPane, BorderLayout.CENTER);

        // 底部：还书按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnReturn = new JButton("还书");
        bottomPanel.add(btnReturn);
        add(bottomPanel, BorderLayout.SOUTH);

        // 事件
        btnLoad.addActionListener(e -> loadBorrowRecords());
        btnReturn.addActionListener(e -> doReturn());
    }

    // 加载读者当前未归还的借阅记录
    private void loadBorrowRecords() {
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

        List<BorrowRecord> list = borrowRecordDAO.findUnreturnedByReader(readerId);
        modelBorrow.setRowCount(0);
        for (BorrowRecord br : list) {
            modelBorrow.addRow(new Object[]{
                    br.getBorrowId(),
                    br.getCopyId(),
                    br.getBorrowDate(),
                    br.getDueDate(),
                    br.getStatus()
            });
        }
    }

    // 执行还书 + 罚款处理
    private void doReturn() {
        int row = tableBorrow.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先在表格中选择一条借阅记录");
            return;
        }

        // 从表格中取出信息
        int borrowId = (int) modelBorrow.getValueAt(row, 0);
        int copyId = (int) modelBorrow.getValueAt(row, 1);
        Date borrowDate = (Date) modelBorrow.getValueAt(row, 2);
        Date dueDate = (Date) modelBorrow.getValueAt(row, 3);

        // 当前归还时间
        Date returnDate = new Date();

        // 1. 更新 borrow_record：设置 return_date，status='returned'
        int n1 = borrowRecordDAO.returnBook(borrowId, returnDate);
        if (n1 <= 0) {
            JOptionPane.showMessageDialog(this, "还书失败（更新借阅记录时出错）");
            return;
        }

        // 2. 更新 book_copy：status='available'
        int n2 = bookCopyDAO.updateStatus(copyId, "available");
        if (n2 <= 0) {
            JOptionPane.showMessageDialog(this, "还书失败（更新副本状态时出错）");
            return;
        }

        // 3. 判断是否逾期并生成罚款记录
        long diffMs = returnDate.getTime() - dueDate.getTime();
        long overDays = diffMs / (1000 * 60 * 60 * 24);
        double fineAmount = 0.0;
        if (overDays > 0) {
            fineAmount = overDays * FINE_PER_DAY;

            String readerIdStr = tfReaderId.getText().trim();
            int readerId = Integer.parseInt(readerIdStr);

            FineRecord fr = new FineRecord();
            fr.setBorrowId(borrowId);
            fr.setReaderId(readerId);
            fr.setAmount(fineAmount);
            fr.setCreatedTime(new Date());
            fr.setStatus("unpaid");

            int n3 = fineRecordDAO.addFine(fr);
            if (n3 <= 0) {
                JOptionPane.showMessageDialog(this, "还书成功，但生成罚款记录失败");
            } else {
                JOptionPane.showMessageDialog(this,
                        "还书成功！逾期 " + overDays + " 天，已生成罚款记录，金额：" + fineAmount + " 元");
            }
        } else {
            JOptionPane.showMessageDialog(this, "还书成功！未逾期，无需罚款。");
        }

        // 刷新借阅列表
        loadBorrowRecords();
    }
}
