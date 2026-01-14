package ui.admin;

import ui.ReaderPanel;
import ui.BookPanel;
import ui.staff.StaffPanel;

import javax.swing.*;

public class AdminMainFrame extends JFrame {

    public AdminMainFrame() {
        setTitle("图书馆管理员系统");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("读者管理", new ReaderPanel());
        tabbedPane.addTab("图书管理", new BookPanel());
        tabbedPane.addTab("员工管理", new StaffPanel());  // 新增


        setContentPane(tabbedPane);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminMainFrame().setVisible(true));
    }
}
