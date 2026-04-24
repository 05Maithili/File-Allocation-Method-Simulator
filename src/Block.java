public class Block {
    private int id;
    private boolean isFree;
    private String allocatedFile; // Name of the file this block belongs to
    private int nextBlock; // For linked allocation (-1 means null or end)
    private boolean isIndexBlock; // For indexed allocation
    private String displayLabel; // Any extra text to show on GUI (e.g. pointers)

    public Block(int id) {
        this.id = id;
        this.isFree = true;
        this.allocatedFile = null;
        this.nextBlock = -1;
        this.isIndexBlock = false;
        this.displayLabel = "";
    }

    public void reset() {
        this.isFree = true;
        this.allocatedFile = null;
        this.nextBlock = -1;
        this.isIndexBlock = false;
        this.displayLabel = "";
    }

    public int getId() { return id; }
    public boolean isFree() { return isFree; }
    public void setFree(boolean free) { isFree = free; }
    
    public String getAllocatedFile() { return allocatedFile; }
    public void setAllocatedFile(String file) { this.allocatedFile = file; }

    public int getNextBlock() { return nextBlock; }
    public void setNextBlock(int next) { this.nextBlock = next; }

    public boolean isIndexBlock() { return isIndexBlock; }
    public void setIndexBlock(boolean isIndex) { this.isIndexBlock = isIndex; }

    public String getDisplayLabel() { return displayLabel; }
    public void setDisplayLabel(String label) { this.displayLabel = label; }
}
