package ui;

import dao.BookCopyDAO;
import dao.BookDAO;
import dao.BorrowRecordDAO;
import entity.Book;
import entity.BookCopy;
import entity.BorrowRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class BorrowPanel extends JPanel {

    private JTextField tfReaderId;

    private JTable tableBook;
    private DefaultTableModel modelBook;

    private JTable tableCopy;
    private DefaultTableModel modelCopy;

    private BookDAO bookDAO = new BookDAO();
    private BookCopyDAO bookCopyDAO = new BookCopyDAO();
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();

    // 借期天数
    private static final int BORROW_DAYS = 7;

    public BorrowPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 顶部：读者ID + 按钮
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("读者ID:"));
        tfReaderId = new JTextField(8);
        topPanel.add(tfReaderId);

        JButton btnLoadBooks = new JButton("加载图书");
        topPanel.add(btnLoadBooks);

        add(topPanel, BorderLayout.NORTH);

        // 中间：左右两个表
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);

        // 左：图书表
        modelBook = new DefaultTableModel(
                new Object[]{"书ID", "书名", "作者", "出版社", "出版年"}, 0
        );
        tableBook = new JTable(modelBook);
        JScrollPane scrollBook = new JScrollPane(tableBook);
        scrollBook.setBorder(BorderFactory.createTitledBorder("图书列表"));
        splitPane.setLeftComponent(scrollBook);

        // 右：副本表
        modelCopy = new DefaultTableModel(
                new Object[]{"副本ID", "馆藏位置", "状态"}, 0
        );
        tableCopy = new JTable(modelCopy);
        JScrollPane scrollCopy = new JScrollPane(tableCopy);
        scrollCopy.setBorder(BorderFactory.createTitledBorder("可借副本"));
        splitPane.setRightComponent(scrollCopy);

        add(splitPane, BorderLayout.CENTER);

        // 底部：借书按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnBorrow = new JButton("借书");
        bottomPanel.add(btnBorrow);
        add(bottomPanel, BorderLayout.SOUTH);

        // 事件绑定
        btnLoadBooks.addActionListener(e -> loadBooks());
        tableBook.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadCopiesForSelectedBook();
            }
        });
        btnBorrow.addActionListener(e -> doBorrow());
    }

    // 加载所有图书
    private void loadBooks() {
        List<Book> list = bookDAO.findAll();
        modelBook.setRowCount(0);
        for (Book b : list) {
            modelBook.addRow(new Object[]{
                    b.getBookId(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getPublisher(),
                    b.getPublishYear()
            });
        }
    }

    // 根据选中的书加载可借副本
    private void loadCopiesForSelectedBook() {
        int row = tableBook.getSelectedRow();
        if (row == -1) {
            modelCopy.setRowCount(0);
            return;
        }
        int bookId = (int) modelBook.getValueAt(row, 0);
        List<BookCopy> copies = bookCopyDAO.findAvailableByBookId(bookId);
        modelCopy.setRowCount(0);
        for (BookCopy c : copies) {
            modelCopy.addRow(new Object[]{
                    c.getCopyId(),
                    c.getLocation(),
                    c.getStatus()
            });
        }
    }

    // 执行借书操作
    private void doBorrow() {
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

        int bookRow = tableBook.getSelectedRow();
        if (bookRow == -1) {
            JOptionPane.showMessageDialog(this, "请先在左侧选择一本图书");
            return;
        }

        int copyRow = tableCopy.getSelectedRow();
        if (copyRow == -1) {
            JOptionPane.showMessageDialog(this, "请在右侧选择一个可借副本");
            return;
        }

        int copyId = (int) modelCopy.getValueAt(copyRow, 0);

        // 构造 BorrowRecord
        BorrowRecord br = new BorrowRecord();
        br.setReaderId(readerId);
        br.setCopyId(copyId);

        Date now = new Date();
        br.setBorrowDate(now);

        Calendar c = Calendar.getInstance();
        c.setTime(now);
        c.add(Calendar.DAY_OF_MONTH, BORROW_DAYS);
        Date due = c.getTime();
        br.setDueDate(due);

        br.setReturnDate(null);
        br.setStatus("borrowed");

        int n = borrowRecordDAO.addBorrowRecord(br);
        if (n > 0) {
            // 更新副本状态
            new BookCopyDAO().updateStatus(copyId, "borrowed");
            JOptionPane.showMessageDialog(this,
                    "借书成功！借阅ID = " + br.getBorrowId() + "，应还日期：" + due);
            // 刷新副本列表
            loadCopiesForSelectedBook();
        } else {
            JOptionPane.showMessageDialog(this, "借书失败，请检查数据");
        }
    }
}
