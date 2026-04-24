import java.util.HashMap;
import java.util.Map;

public class Disk {
    private Block[] blocks;
    private int totalBlocks;
    private Map<String, FileRecord> directory;

    public Disk(int totalBlocks) {
        this.totalBlocks = totalBlocks;
        this.blocks = new Block[totalBlocks];
        for (int i = 0; i < totalBlocks; i++) {
            this.blocks[i] = new Block(i);
        }
        this.directory = new HashMap<>();
    }

    public Block[] getBlocks() { return blocks; }
    public int getTotalBlocks() { return totalBlocks; }
    public Map<String, FileRecord> getDirectory() { return directory; }

    public int getFreeBlockCount() {
        int count = 0;
        for (Block b : blocks) {
            if (b.isFree()) count++;
        }
        return count;
    }

    public FileRecord getFile(String name) {
        return directory.get(name);
    }
    
    public void addFile(FileRecord file) {
        directory.put(file.getName(), file);
    }
    
    public void removeFile(String name) {
        directory.remove(name);
    }
}
