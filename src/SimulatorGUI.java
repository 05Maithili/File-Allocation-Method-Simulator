import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

public class SimulatorGUI extends JFrame {

    public SimulatorGUI() {
        setTitle("File Allocation Method Simulator");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // We use a fixed size disk for the demo, e.g., 64 blocks
        int diskSize = 64;

        JTabbedPane tabbedPane = new JTabbedPane();

        // 1. Contiguous Allocation Tab
        ContiguousPanel contiguousPanel = new ContiguousPanel(diskSize);
        tabbedPane.addTab("Contiguous Allocation", contiguousPanel);

        // 2. Linked Allocation Tab
        LinkedPanel linkedPanel = new LinkedPanel(diskSize);
        tabbedPane.addTab("Linked Allocation", linkedPanel);

        // 3. Indexed Allocation Tab
        IndexedPanel indexedPanel = new IndexedPanel(diskSize);
        tabbedPane.addTab("Indexed Allocation", indexedPanel);

        setLayout(new BorderLayout());
        
        // Add a nice header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel titleLabel = new JLabel("File Allocation Strategy Simulator", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        JLabel subTitleLabel = new JLabel("Visualizing Contiguous, Linked, and Indexed Allocation", SwingConstants.LEFT);
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subTitleLabel.setForeground(Color.GRAY);
        headerPanel.add(subTitleLabel, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);

        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(tabbedPane, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        // Set Look and Feel to FlatLaf Dark
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        SwingUtilities.invokeLater(() -> {
            SimulatorGUI gui = new SimulatorGUI();
            gui.setVisible(true);
        });
    }
}
