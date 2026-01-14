package ui.staff;

import dao.StaffDAO;
import entity.Staff;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StaffPanel extends JPanel {

    private JTextField tfId;
    private JTextField tfUsername;
    private JTextField tfName;
    private JComboBox<String> cbRole;
    private JTextField tfPhone;
    private JComboBox<String> cbStatus;

    private JTable table;
    private DefaultTableModel model;

    private StaffDAO staffDAO = new StaffDAO();

    public StaffPanel() {
        initUI();
        loadStaff();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 上半部分：表单
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.anchor = GridBagConstraints.WEST;

        tfId = new JTextField(5);
        tfId.setEditable(false);
        tfUsername = new JTextField(10);
        tfName = new JTextField(10);
        cbRole = new JComboBox<>(new String[]{"admin", "clerk"});
        tfPhone = new JTextField(10);
        cbStatus = new JComboBox<>(new String[]{"active", "disabled"});

        int row = 0;

        gc.gridx = 0; gc.gridy = row;
        formPanel.add(new JLabel("ID:"), gc);
        gc.gridx = 1;
        formPanel.add(tfId, gc);

        gc.gridx = 2;
        formPanel.add(new JLabel("用户名:"), gc);
        gc.gridx = 3;
        formPanel.add(tfUsername, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        formPanel.add(new JLabel("姓名:"), gc);
        gc.gridx = 1;
        formPanel.add(tfName, gc);

        gc.gridx = 2;
        formPanel.add(new JLabel("角色:"), gc);
        gc.gridx = 3;
        formPanel.add(cbRole, gc);

        row++;
        gc.gridx = 0; gc.gridy = row;
        formPanel.add(new JLabel("电话:"), gc);
        gc.gridx = 1;
        formPanel.add(tfPhone, gc);

        gc.gridx = 2;
        formPanel.add(new JLabel("状态:"), gc);
        gc.gridx = 3;
        formPanel.add(cbStatus, gc);

        add(formPanel, BorderLayout.NORTH);

        // 中间：表格
        model = new DefaultTableModel(
                new Object[]{"ID", "用户名", "姓名", "角色", "电话", "状态"}, 0
        );
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("员工列表"));
        add(scrollPane, BorderLayout.CENTER);

        // 下部：按钮
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdd = new JButton("新增");
        JButton btnUpdate = new JButton("修改");
        JButton btnDisable = new JButton("停用");
        JButton btnEnable = new JButton("启用");
        JButton btnRefresh = new JButton("刷新");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDisable);
        btnPanel.add(btnEnable);
        btnPanel.add(btnRefresh);

        add(btnPanel, BorderLayout.SOUTH);

        // 事件绑定
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromTable();
            }
        });

        btnAdd.addActionListener(e -> doAdd());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDisable.addActionListener(e -> doDisable());
        btnEnable.addActionListener(e -> doEnable());
        btnRefresh.addActionListener(e -> loadStaff());
    }

    // 从数据库加载员工列表
    private void loadStaff() {
        List<Staff> list = staffDAO.findAll();
        model.setRowCount(0);
        for (Staff s : list) {
            model.addRow(new Object[]{
                    s.getStaffId(),
                    s.getUsername(),
                    s.getName(),
                    s.getRole(),
                    s.getPhone(),
                    s.getStatus()
            });
        }
    }

    // 选中表格时，把数据带到上面表单
    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        tfId.setText(String.valueOf(model.getValueAt(row, 0)));
        tfUsername.setText(String.valueOf(model.getValueAt(row, 1)));
        tfName.setText(String.valueOf(model.getValueAt(row, 2)));
        cbRole.setSelectedItem(model.getValueAt(row, 3));
        tfPhone.setText(String.valueOf(model.getValueAt(row, 4)));
        cbStatus.setSelectedItem(model.getValueAt(row, 5));
    }

    // 新增
    private void doAdd() {
        String username = tfUsername.getText().trim();
        String name = tfName.getText().trim();
        String role = (String) cbRole.getSelectedItem();
        String phone = tfPhone.getText().trim();
        String status = (String) cbStatus.getSelectedItem();

        if (username.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和姓名不能为空");
            return;
        }

        Staff s = new Staff();
        s.setUsername(username);
        s.setName(name);
        s.setRole(role);
        s.setPhone(phone);
        s.setStatus(status);

        int n = staffDAO.addStaff(s);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "新增成功，ID=" + s.getStaffId());
            loadStaff();
        } else {
            JOptionPane.showMessageDialog(this, "新增失败");
        }
    }

    // 修改
    private void doUpdate() {
        String idStr = tfId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先在表格中选择一条记录");
            return;
        }

        int staffId = Integer.parseInt(idStr);
        String username = tfUsername.getText().trim();
        String name = tfName.getText().trim();
        String role = (String) cbRole.getSelectedItem();
        String phone = tfPhone.getText().trim();
        String status = (String) cbStatus.getSelectedItem();

        Staff s = new Staff();
        s.setStaffId(staffId);
        s.setUsername(username);
        s.setName(name);
        s.setRole(role);
        s.setPhone(phone);
        s.setStatus(status);

        int n = staffDAO.updateStaff(s);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "修改成功");
            loadStaff();
        } else {
            JOptionPane.showMessageDialog(this, "修改失败");
        }
    }

    // 停用
    private void doDisable() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条记录");
            return;
        }
        int staffId = (int) model.getValueAt(row, 0);
        int n = staffDAO.disableStaff(staffId);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "已停用");
            loadStaff();
        } else {
            JOptionPane.showMessageDialog(this, "操作失败");
        }
    }

    // 启用
    private void doEnable() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条记录");
            return;
        }
        int staffId = (int) model.getValueAt(row, 0);
        int n = staffDAO.enableStaff(staffId);
        if (n > 0) {
            JOptionPane.showMessageDialog(this, "已启用");
            loadStaff();
        } else {
            JOptionPane.showMessageDialog(this, "操作失败");
        }
    }
}
