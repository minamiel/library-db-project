package ui;

import dao.BookDAO;
import entity.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField tfTitle;
    private JTextField tfAuthor;
    private JTextField tfPublisher;
    private JTextField tfPublishYear;
    private JTextField tfIsbn;
    private JTextField tfPrice;
    private JTextField tfCategoryId;

    private BookDAO bookDAO = new BookDAO();

    public BookPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 顶部按钮
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnLoad = new JButton("加载全部图书");
        topPanel.add(btnLoad);
        add(topPanel, BorderLayout.NORTH);

        // 表格
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "书名", "作者", "出版社", "出版年", "ISBN", "价格", "分类ID"},
                0
        );
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 底部：使用 GridBagLayout 让表单对齐
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 5, 3, 5);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weighty = 0;

        tfTitle = new JTextField(12);
        tfAuthor = new JTextField(12);
        tfPublisher = new JTextField(12);
        tfPublishYear = new JTextField(8);
        tfIsbn = new JTextField(12);
        tfPrice = new JTextField(8);
        tfCategoryId = new JTextField(8);

        JButton btnAdd = new JButton("新增图书");

        int row = 0;

        // 第一行：书名 作者 出版社
        gc.gridy = row;
        gc.weightx = 0;

        gc.gridx = 0;
        bottomPanel.add(new JLabel("书名:"), gc);
        gc.gridx = 1;
        gc.weightx = 1;
        bottomPanel.add(tfTitle, gc);

        gc.gridx = 2;
        gc.weightx = 0;
        bottomPanel.add(new JLabel("作者:"), gc);
        gc.gridx = 3;
        gc.weightx = 1;
        bottomPanel.add(tfAuthor, gc);

        gc.gridx = 4;
        gc.weightx = 0;
        bottomPanel.add(new JLabel("出版社:"), gc);
        gc.gridx = 5;
        gc.weightx = 1;
        bottomPanel.add(tfPublisher, gc);

        // 第二行：出版年 ISBN 价格 分类ID
        row++;
        gc.gridy = row;

        gc.gridx = 0;
        gc.weightx = 0;
        bottomPanel.add(new JLabel("出版年:"), gc);
        gc.gridx = 1;
        gc.weightx = 1;
        bottomPanel.add(tfPublishYear, gc);

        gc.gridx = 2;
        gc.weightx = 0;
        bottomPanel.add(new JLabel("ISBN:"), gc);
        gc.gridx = 3;
        gc.weightx = 1;
        bottomPanel.add(tfIsbn, gc);

        gc.gridx = 4;
        gc.weightx = 0;
        bottomPanel.add(new JLabel("价格:"), gc);
        gc.gridx = 5;
        gc.weightx = 1;
        bottomPanel.add(tfPrice, gc);

        // 第三行：分类ID + 新增按钮
        row++;
        gc.gridy = row;

        gc.gridx = 0;
        gc.weightx = 0;
        bottomPanel.add(new JLabel("分类ID:"), gc);
        gc.gridx = 1;
        gc.weightx = 1;
        bottomPanel.add(tfCategoryId, gc);

        // 占位，把中间空出来
        gc.gridx = 2;
        gc.gridwidth = 3;
        gc.weightx = 1;
        bottomPanel.add(Box.createHorizontalGlue(), gc);

        // 按钮在最右侧
        gc.gridx = 5;
        gc.gridwidth = 1;
        gc.weightx = 0;
        gc.anchor = GridBagConstraints.EAST;
        bottomPanel.add(btnAdd, gc);

        add(bottomPanel, BorderLayout.SOUTH);

        // 事件：加载
        btnLoad.addActionListener(e -> loadBooks());

        // 事件：新增
        btnAdd.addActionListener(e -> addBook());
    }

    // 从数据库加载全部图书
    private void loadBooks() {
        List<Book> list = bookDAO.findAll();
        tableModel.setRowCount(0); // 清空表格

        for (Book b : list) {
            tableModel.addRow(new Object[]{
                    b.getBookId(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getPublisher(),
                    b.getPublishYear(),
                    b.getIsbn(),
                    b.getPrice(),
                    b.getCategoryId()
            });
        }
    }

    // 新增图书
    private void addBook() {
        String title = tfTitle.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "书名不能为空");
            return;
        }

        Book b = new Book();
        b.setTitle(title);
        b.setAuthor(tfAuthor.getText().trim());
        b.setPublisher(tfPublisher.getText().trim());

        String pyStr = tfPublishYear.getText().trim();
        if (!pyStr.isEmpty()) {
            try {
                b.setPublishYear(Integer.parseInt(pyStr));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "出版年必须是整数");
                return;
            }
        }

        b.setIsbn(tfIsbn.getText().trim());

        String priceStr = tfPrice.getText().trim();
        if (!priceStr.isEmpty()) {
            try {
                b.setPrice(Double.parseDouble(priceStr));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "价格必须是数字");
                return;
            }
        }

        String cidStr = tfCategoryId.getText().trim();
        if (!cidStr.isEmpty()) {
            try {
                b.setCategoryId(Integer.parseInt(cidStr));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "分类ID必须是整数");
                return;
            }
        }

        int n = bookDAO.addBook(b);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "新增成功");
            loadBooks(); // 刷新表格
        } else {
            JOptionPane.showMessageDialog(this, "新增失败");
        }
    }
}
