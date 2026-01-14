package ui.reader;

import dao.BookCopyDAO;
import dao.BookDAO;
import dao.BorrowRecordDAO;
import dao.ReaderDAO;
import entity.Book;
import entity.BookCopy;
import entity.BorrowRecord;
import entity.Reader;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class ReaderBorrowPanel extends JPanel {

    private JTextField tfPhone;
    private JLabel lbReaderInfo;

    private JTable tableBook;
    private DefaultTableModel modelBook;

    private JTable tableCopy;
    private DefaultTableModel modelCopy;

    private Reader currentReader; // 绑定的读者

    private ReaderDAO readerDAO = new ReaderDAO();
    private BookDAO bookDAO = new BookDAO();
    private BookCopyDAO bookCopyDAO = new BookCopyDAO();
    private BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();

    private static final int BORROW_DAYS = 7;

    public ReaderBorrowPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 顶部：手机号绑定
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("手机号:"));
        tfPhone = new JTextField(12);
        topPanel.add(tfPhone);
        JButton btnBind = new JButton("确认读者");
        topPanel.add(btnBind);

        lbReaderInfo = new JLabel("当前未绑定读者");
        topPanel.add(lbReaderInfo);

        JButton btnLoadBooks = new JButton("加载图书");
        topPanel.add(btnLoadBooks);

        add(topPanel, BorderLayout.NORTH);

        // 中间：左右表格
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);

        modelBook = new DefaultTableModel(
                new Object[]{"书ID", "书名", "作者", "出版社", "出版年"}, 0
        );
        tableBook = new JTable(modelBook);
        splitPane.setLeftComponent(new JScrollPane(tableBook));

        modelCopy = new DefaultTableModel(
                new Object[]{"副本ID", "馆藏位置", "状态"}, 0
        );
        tableCopy = new JTable(modelCopy);
        splitPane.setRightComponent(new JScrollPane(tableCopy));

        add(splitPane, BorderLayout.CENTER);

        // 底部：借书
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnBorrow = new JButton("借书");
        bottomPanel.add(btnBorrow);
        add(bottomPanel, BorderLayout.SOUTH);

        // 事件
        btnBind.addActionListener(e -> bindReader());
        btnLoadBooks.addActionListener(e -> loadBooks());
        tableBook.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadCopiesForSelectedBook();
            }
        });
        btnBorrow.addActionListener(e -> doBorrow());
    }

    private void bindReader() {
        String phone = tfPhone.getText().trim();
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入手机号");
            return;
        }
        Reader r = readerDAO.findByPhone(phone);
        if (r == null) {
            JOptionPane.showMessageDialog(this, "未找到该手机号对应的读者，请先注册");
            currentReader = null;
            lbReaderInfo.setText("当前未绑定读者");
        } else {
            currentReader = r;
            lbReaderInfo.setText("当前读者：" + r.getName() + " (ID:" + r.getReaderId() + ")");
        }
    }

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

    private void doBorrow() {
        if (currentReader == null) {
            JOptionPane.showMessageDialog(this, "请先通过手机号绑定读者");
            return;
        }
        int bookRow = tableBook.getSelectedRow();
        if (bookRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一本图书");
            return;
        }
        int copyRow = tableCopy.getSelectedRow();
        if (copyRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个可借副本");
            return;
        }

        int copyId = (int) modelCopy.getValueAt(copyRow, 0);

        BorrowRecord br = new BorrowRecord();
        br.setReaderId(currentReader.getReaderId());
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
            bookCopyDAO.updateStatus(copyId, "borrowed");
            JOptionPane.showMessageDialog(this, "借书成功，应还日期：" + due);
            loadCopiesForSelectedBook();
        } else {
            JOptionPane.showMessageDialog(this, "借书失败");
        }
    }
}
