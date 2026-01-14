package ui;

import dao.ReaderDAO;
import entity.Reader;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReaderPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private ReaderDAO readerDAO = new ReaderDAO();

    // 新增读者相关控件
    private JTextField txtName;
    private JTextField txtGender;
    private JTextField txtPhone;
    private JTextField txtIdCard;
    private JComboBox<String> cbStatus;

    public ReaderPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 1. 上方按钮区域（加载全部读者）
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnLoad = new JButton("加载全部读者");
        topPanel.add(btnLoad);
        add(topPanel, BorderLayout.NORTH);

        // 2. 中间表格区域
        String[] columnNames = {"ID", "姓名", "性别", "电话", "证件号", "注册日期", "状态"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // 3. 下方新增读者区域
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        txtName = new JTextField(10);
        txtGender = new JTextField(5); // 填 M 或 F 或 男/女
        txtPhone = new JTextField(12);
        txtIdCard = new JTextField(12);
        cbStatus = new JComboBox<>(new String[]{"normal", "paused", "cancelled"});

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        bottomPanel.add(new JLabel("姓名："), gbc);
        gbc.gridx = 1;
        bottomPanel.add(txtName, gbc);

        gbc.gridx = 2;
        bottomPanel.add(new JLabel("性别："), gbc);
        gbc.gridx = 3;
        bottomPanel.add(txtGender, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        bottomPanel.add(new JLabel("电话："), gbc);
        gbc.gridx = 1;
        bottomPanel.add(txtPhone, gbc);

        gbc.gridx = 2;
        bottomPanel.add(new JLabel("证件号："), gbc);
        gbc.gridx = 3;
        bottomPanel.add(txtIdCard, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        bottomPanel.add(new JLabel("状态："), gbc);
        gbc.gridx = 1;
        bottomPanel.add(cbStatus, gbc);

        JButton btnAdd = new JButton("新增读者");
        gbc.gridx = 2;
        bottomPanel.add(btnAdd, gbc);

        add(bottomPanel, BorderLayout.SOUTH);

        // 4. 事件绑定
        btnLoad.addActionListener(e -> loadReaders());
        btnAdd.addActionListener(e -> addReader());
    }

    // 从数据库加载所有读者
    private void loadReaders() {
        tableModel.setRowCount(0); // 清空表格

        List<Reader> readers = readerDAO.findAll();
        for (Reader r : readers) {
            Object[] row = new Object[]{
                    r.getReaderId(),
                    r.getName(),
                    r.getGender(),
                    r.getPhone(),
                    r.getIdCard(),
                    r.getRegisterDate(),
                    r.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    // 新增读者
    private void addReader() {
        String name = txtName.getText().trim();
        String gender = txtGender.getText().trim();
        String phone = txtPhone.getText().trim();
        String idCard = txtIdCard.getText().trim();
        String status = (String) cbStatus.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "姓名不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Reader r = new Reader();
        r.setName(name);
        r.setGender(gender);
        r.setPhone(phone);
        r.setIdCard(idCard);
        r.setStatus(status);
        // 注册日期在 DAO 里直接用当前日期，这里可以不设置

        int n = readerDAO.addReader(r);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "新增成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            // 清空输入框
            txtName.setText("");
            txtGender.setText("");
            txtPhone.setText("");
            txtIdCard.setText("");
            cbStatus.setSelectedIndex(0);
            // 重新加载表格
            loadReaders();
        } else {
            JOptionPane.showMessageDialog(this, "新增失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}
