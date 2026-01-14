package ui.reader;

import javax.swing.*;

public class ReaderMainFrame extends JFrame {

    public ReaderMainFrame() {
        setTitle("图书馆读者端");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("读者注册", new ReaderRegisterPanel());
        tabbedPane.addTab("我要借书", new ReaderBorrowPanel());
        tabbedPane.addTab("我要预约", new ReaderReservePanel());
        tabbedPane.addTab("查找图书", new ReaderSearchBookPanel());

        setContentPane(tabbedPane);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReaderMainFrame().setVisible(true));
    }
}
