import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public abstract class AllocationPanelBase extends JPanel {
    protected Disk disk;
    protected DiskPanel diskPanel;
    protected JTextArea logArea;
    protected String selectedFileName = "";
    protected int selectedFileBlocks = 0;
    protected JLabel selectedFileLabel;
    protected JComboBox<String> deleteComboBox;

    public AllocationPanelBase(int totalBlocks) {
        this.disk = new Disk(totalBlocks);
        this.diskPanel = new DiskPanel(disk);
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Left Panel for Controls
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setPreferredSize(new Dimension(250, 0));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Add File Section
        JButton browseBtn = new JButton("Browse File...");
        browseBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        browseBtn.addActionListener(e -> handleBrowseFile());
        controlPanel.add(browseBtn);
        controlPanel.add(Box.createVerticalStrut(10));
        
        selectedFileLabel = new JLabel("No file selected.");
        selectedFileLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        controlPanel.add(selectedFileLabel);
        controlPanel.add(Box.createVerticalStrut(10));

        JButton allocateBtn = new JButton("Allocate File");
        allocateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        allocateBtn.addActionListener(e -> handleAllocate());
        controlPanel.add(allocateBtn);
        controlPanel.add(Box.createVerticalStrut(20));

        // Delete File Section
        controlPanel.add(new JLabel("Delete File:"));
        deleteComboBox = new JComboBox<>();
        deleteComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        controlPanel.add(deleteComboBox);
        controlPanel.add(Box.createVerticalStrut(10));

        JButton deleteBtn = new JButton("Delete File");
        deleteBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        deleteBtn.addActionListener(e -> handleDelete());
        controlPanel.add(deleteBtn);
        controlPanel.add(Box.createVerticalStrut(20));

        // Logs
        controlPanel.add(new JLabel("Logs:"));
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(logArea);
        controlPanel.add(scrollPane);

        add(controlPanel, BorderLayout.WEST);

        // Right Panel for Disk Map
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        rightPanel.add(new JLabel("Disk Map (" + disk.getTotalBlocks() + " blocks)", SwingConstants.CENTER), BorderLayout.NORTH);
        rightPanel.add(diskPanel, BorderLayout.CENTER);

        add(rightPanel, BorderLayout.CENTER);
    }

    protected void handleBrowseFile() {
        JFileChooser fileChooser = new JFileChooser(".");
        fileChooser.setDialogTitle("Select a File for Allocation");
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            selectedFileName = file.getName();
            long bytes = file.length();
            // 1 Block = 1KB (1024 bytes)
            selectedFileBlocks = (int) Math.max(1, Math.ceil((double) bytes / 1024.0));
            selectedFileLabel.setText("<html><center><b>" + selectedFileName + "</b><br>(" + bytes + " bytes = " + selectedFileBlocks + " blocks)</center></html>");
        }
    }

    protected void handleAllocate() {
        if (selectedFileName.isEmpty() || selectedFileBlocks <= 0) {
            logError("No file selected.");
            return;
        }
        if (disk.getFile(selectedFileName) != null) {
            logError("File '" + selectedFileName + "' already exists.");
            return;
        }

        boolean success = allocateFile(selectedFileName, selectedFileBlocks);
        if (success) {
            deleteComboBox.addItem(selectedFileName);
            selectedFileName = "";
            selectedFileBlocks = 0;
            selectedFileLabel.setText("No file selected.");
            diskPanel.refresh();
        }
    }

    protected void handleDelete() {
        String name = (String) deleteComboBox.getSelectedItem();
        if (name == null || name.isEmpty()) return;

        deleteFile(name);
        deleteComboBox.removeItem(name);
        diskPanel.refresh();
    }

    protected void log(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    protected void logError(String message) {
        logArea.append("[ERROR] " + message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // Abstract methods to be implemented by specific allocation strategies
    protected abstract boolean allocateFile(String name, int size);
    protected abstract void deleteFile(String name);
}
