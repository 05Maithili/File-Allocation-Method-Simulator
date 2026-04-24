import javax.swing.*;
import java.awt.*;

public class DiskPanel extends JPanel {
    private Disk disk;
    private JPanel[] blockPanels;
    private JLabel[] blockLabels;

    public DiskPanel(Disk disk) {
        this.disk = disk;
        initializeUI();
    }

    private void initializeUI() {
        int total = disk.getTotalBlocks();
        int cols = (int) Math.ceil(Math.sqrt(total));
        int rows = (int) Math.ceil((double) total / cols);

        setLayout(new GridLayout(rows, cols, 2, 2));
        setBackground(Color.DARK_GRAY);
        setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

        blockPanels = new JPanel[total];
        blockLabels = new JLabel[total];

        for (int i = 0; i < total; i++) {
            JPanel p = new JPanel(new BorderLayout());
            p.setBackground(Color.WHITE);
            p.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            
            JLabel l = new JLabel(String.valueOf(i), SwingConstants.CENTER);
            l.setFont(new Font("Arial", Font.PLAIN, 10));
            blockLabels[i] = l;
            
            p.add(l, BorderLayout.CENTER);
            blockPanels[i] = p;
            add(p);
        }
    }

    public void refresh() {
        Block[] blocks = disk.getBlocks();
        for (int i = 0; i < blocks.length; i++) {
            Block b = blocks[i];
            if (b.isFree()) {
                blockPanels[i].setBackground(Color.WHITE);
                blockLabels[i].setText(String.valueOf(i));
                blockLabels[i].setToolTipText("Block " + i + " (Free)");
            } else {
                // Different colors based on states
                if (b.isIndexBlock()) {
                    blockPanels[i].setBackground(new Color(255, 165, 0)); // Orange
                } else {
                    // Generate a color based on filename hash to differentiate files
                    int hash = b.getAllocatedFile().hashCode();
                    int red = (hash & 0xFF0000) >> 16;
                    int green = (hash & 0x00FF00) >> 8;
                    int blue = (hash & 0x0000FF);
                    // Ensure the color is not too dark or too bright
                    red = (red % 128) + 64;
                    green = (green % 128) + 64;
                    blue = (blue % 128) + 64;
                    blockPanels[i].setBackground(new Color(red, green, blue));
                }

                String text = b.getAllocatedFile() != null ? b.getAllocatedFile() : "";
                if (b.getDisplayLabel() != null && !b.getDisplayLabel().isEmpty()) {
                    text += " (" + b.getDisplayLabel() + ")";
                }

                blockLabels[i].setText("<html><center>" + i + "<br><b>" + text + "</b></center></html>");
                blockLabels[i].setToolTipText("Block " + i + " allocated to " + b.getAllocatedFile());
            }
        }
    }
}
