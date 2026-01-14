package ui.reader;

import dao.BookDAO;
import dao.BookCopyDAO;
import entity.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReaderSearchBookPanel extends JPanel {

    private JTextField tfKeyword;
    private JTable tableResult;
    private DefaultTableModel modelResult;

    private BookDAO bookDAO = new BookDAO();
    private BookCopyDAO bookCopyDAO = new BookCopyDAO();

    public ReaderSearchBookPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 顶部：搜索框 + 按钮
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("关键字(书名/作者/ISBN/ID):"));
        tfKeyword = new JTextField(20);
        topPanel.add(tfKeyword);
        JButton btnSearch = new JButton("搜索");
        topPanel.add(btnSearch);

        add(topPanel, BorderLayout.NORTH);

        // 中间：结果表格
        modelResult = new DefaultTableModel(
                new Object[]{"书ID", "书名", "作者", "分类ID", "出版社", "可借数量", "典型位置"}, 0
        );
        tableResult = new JTable(modelResult);
        JScrollPane scrollPane = new JScrollPane(tableResult);
        scrollPane.setBorder(BorderFactory.createTitledBorder("搜索结果"));
        add(scrollPane, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> doSearch());
    }

    private void doSearch() {
        String keyword = tfKeyword.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入关键字");
            return;
        }

        List<Book> list = bookDAO.searchBooks(keyword);
        modelResult.setRowCount(0);

        for (Book b : list) {
            int availableCount = bookCopyDAO.countAvailableByBookId(b.getBookId());
            String location = bookCopyDAO.findOneLocationByBookId(b.getBookId());
            modelResult.addRow(new Object[]{
                    b.getBookId(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getCategoryId(),
                    b.getPublisher(),
                    availableCount,
                    location == null ? "" : location
            });
        }
    }
}
