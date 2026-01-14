package ui.reader;

import dao.ReaderDAO;
import entity.Reader;

import javax.swing.*;
import java.awt.*;
import java.util.Date;

public class ReaderRegisterPanel extends JPanel {

    private JTextField tfName;
    private JComboBox<String> cbGender;
    private JTextField tfPhone;
    private JTextField tfIdCard;

    private ReaderDAO readerDAO = new ReaderDAO();

    public ReaderRegisterPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lbName = new JLabel("姓名:");
        JLabel lbGender = new JLabel("性别:");
        JLabel lbPhone = new JLabel("手机号:");
        JLabel lbIdCard = new JLabel("证件号:");

        tfName = new JTextField(15);
        cbGender = new JComboBox<>(new String[]{"男", "女"});
        tfPhone = new JTextField(15);
        tfIdCard = new JTextField(18);

        JButton btnRegister = new JButton("注册");

        gc.gridx = 0; gc.gridy = 0;
        add(lbName, gc);
        gc.gridx = 1;
        add(tfName, gc);

        gc.gridx = 0; gc.gridy = 1;
        add(lbGender, gc);
        gc.gridx = 1;
        add(cbGender, gc);

        gc.gridx = 0; gc.gridy = 2;
        add(lbPhone, gc);
        gc.gridx = 1;
        add(tfPhone, gc);

        gc.gridx = 0; gc.gridy = 3;
        add(lbIdCard, gc);
        gc.gridx = 1;
        add(tfIdCard, gc);

        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        add(btnRegister, gc);

        btnRegister.addActionListener(e -> doRegister());
    }

    private void doRegister() {
        String name = tfName.getText().trim();
        String phone = tfPhone.getText().trim();
        String idCard = tfIdCard.getText().trim();
        String gender = (String) cbGender.getSelectedItem();

        if (name.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "姓名和手机号不能为空");
            return;
        }

        // 检查手机号是否已被注册
        if (readerDAO.findByPhone(phone) != null) {
            JOptionPane.showMessageDialog(this, "该手机号已注册，请勿重复注册");
            return;
        }

        Reader r = new Reader();
        r.setName(name);
        r.setGender(gender);
        r.setPhone(phone);
        r.setIdCard(idCard);
        r.setRegisterDate(new Date());
        r.setStatus("正常");

        int n = readerDAO.addReader(r);
        if (n > 0) {
            JOptionPane.showMessageDialog(this,
                    "注册成功！您的读者编号为：" + r.getReaderId() + "，请记住您的手机号。");
        } else {
            JOptionPane.showMessageDialog(this, "注册失败，请稍后再试");
        }
    }
}
