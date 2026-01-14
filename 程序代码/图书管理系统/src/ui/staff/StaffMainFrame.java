package ui.staff;

import ui.ReturnPanel;
import ui.FinePanel;

import javax.swing.*;

public class StaffMainFrame extends JFrame {

    public StaffMainFrame() {
        setTitle("图书馆前台系统");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();

        // 前台负责“标记”操作：还书、罚款、预约
        tabbedPane.addTab("还书", new ReturnPanel());
        tabbedPane.addTab("罚款管理", new FinePanel());
        tabbedPane.addTab("预约处理", new ReservationManagePanel());

        setContentPane(tabbedPane);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StaffMainFrame().setVisible(true));
    }
}
