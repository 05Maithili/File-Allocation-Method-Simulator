import java.util.ArrayList;
import java.util.List;

public class FileRecord {
    private String name;
    private int size;
    private int startBlock;
    // For storing allocated block ids, useful for indexed and linked logging
    private List<Integer> allocatedBlocks;
    
    public FileRecord(String name, int size) {
        this.name = name;
        this.size = size;
        this.startBlock = -1;
        this.allocatedBlocks = new ArrayList<>();
    }
    
    public String getName() { return name; }
    public int getSize() { return size; }
    
    public int getStartBlock() { return startBlock; }
    public void setStartBlock(int startBlock) { this.startBlock = startBlock; }
    
    public List<Integer> getAllocatedBlocks() { return allocatedBlocks; }
    public void addAllocatedBlock(int blockId) { this.allocatedBlocks.add(blockId); }
}
