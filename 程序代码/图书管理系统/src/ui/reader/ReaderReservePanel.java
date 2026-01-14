package ui.reader;

import dao.BookDAO;
import dao.ReaderDAO;
import dao.ReservationDAO;
import entity.Book;
import entity.Reader;
import entity.Reservation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;
import java.util.List;

public class ReaderReservePanel extends JPanel {

    private JTextField tfPhone;
    private JLabel lbReaderInfo;

    private JTable tableBook;
    private DefaultTableModel modelBook;

    private JTable tableReservation;
    private DefaultTableModel modelReservation;

    private Reader currentReader;

    private ReaderDAO readerDAO = new ReaderDAO();
    private BookDAO bookDAO = new BookDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();

    public ReaderReservePanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 顶部：手机号绑定 + 加载图书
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

        // 中间：上下分割，上是图书列表，下是我的预约列表
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(250);

        // 上：图书列表
        modelBook = new DefaultTableModel(
                new Object[]{"书ID", "书名", "作者", "出版社", "出版年"}, 0
        );
        tableBook = new JTable(modelBook);
        JScrollPane scrollBook = new JScrollPane(tableBook);
        scrollBook.setBorder(BorderFactory.createTitledBorder("图书列表"));
        splitPane.setTopComponent(scrollBook);

        // 下：我的预约
        modelReservation = new DefaultTableModel(
                new Object[]{"预约ID", "图书ID", "预约时间", "状态"}, 0
        );
        tableReservation = new JTable(modelReservation);
        JScrollPane scrollRes = new JScrollPane(tableReservation);
        scrollRes.setBorder(BorderFactory.createTitledBorder("我的预约"));
        splitPane.setBottomComponent(scrollRes);

        add(splitPane, BorderLayout.CENTER);

        // 底部：预约按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnReserve = new JButton("预约选中图书");
        bottomPanel.add(btnReserve);
        add(bottomPanel, BorderLayout.SOUTH);

        // 事件绑定
        btnBind.addActionListener(e -> bindReader());
        btnLoadBooks.addActionListener(e -> loadBooks());
        btnReserve.addActionListener(e -> doReserve());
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
            modelReservation.setRowCount(0);
        } else {
            currentReader = r;
            lbReaderInfo.setText("当前读者：" + r.getName() + " (ID:" + r.getReaderId() + ")");
            loadReservations(); // 绑定成功后加载他的预约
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

    private void loadReservations() {
        if (currentReader == null) {
            modelReservation.setRowCount(0);
            return;
        }
        List<Reservation> list = reservationDAO.findByReaderId(currentReader.getReaderId());
        modelReservation.setRowCount(0);
        for (Reservation r : list) {
            modelReservation.addRow(new Object[]{
                    r.getReservationId(),
                    r.getBookId(),
                    r.getReservationDate(),
                    r.getStatus()
            });
        }
    }

    private void doReserve() {
        if (currentReader == null) {
            JOptionPane.showMessageDialog(this, "请先通过手机号绑定读者");
            return;
        }
        int row = tableBook.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先在上方选择一本图书");
            return;
        }

        int bookId = (int) modelBook.getValueAt(row, 0);

        // 防止同一读者对同一本书重复预约
        if (reservationDAO.existsActiveReservation(currentReader.getReaderId(), bookId)) {
            JOptionPane.showMessageDialog(this, "您已预约过这本书，请不要重复预约");
            return;
        }

        Reservation r = new Reservation();
        r.setReaderId(currentReader.getReaderId());
        r.setBookId(bookId);
        r.setReservationDate(new Date());
        r.setStatus("active");

        int n = reservationDAO.addReservation(r);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "预约成功，预约ID：" + r.getReservationId());
            loadReservations();
        } else {
            JOptionPane.showMessageDialog(this, "预约失败，请稍后再试");
        }
    }

}
