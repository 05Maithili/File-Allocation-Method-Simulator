public class ContiguousPanel extends AllocationPanelBase {
    
    public ContiguousPanel(int totalBlocks) {
        super(totalBlocks);
    }

    @Override
    protected boolean allocateFile(String name, int size) {
        if (size > disk.getFreeBlockCount()) {
            logError("Not enough free space overall for file '" + name + "'.");
            return false;
        }

        Block[] blocks = disk.getBlocks();
        int bestStart = -1;
        int currentStart = -1;
        int currentCount = 0;

        // First-fit algorithm for simplicity
        for (int i = 0; i < blocks.length; i++) {
            if (blocks[i].isFree()) {
                if (currentCount == 0) {
                    currentStart = i;
                }
                currentCount++;
                if (currentCount == size) {
                    bestStart = currentStart;
                    break;
                }
            } else {
                currentCount = 0;
            }
        }

        if (bestStart == -1) {
            logError("Failed to allocate file '" + name + "'. No contiguous block of size " + size + " found (External Fragmentation).");
            return false;
        }

        FileRecord file = new FileRecord(name, size);
        file.setStartBlock(bestStart);

        for (int i = bestStart; i < bestStart + size; i++) {
            blocks[i].setFree(false);
            blocks[i].setAllocatedFile(name);
            file.addAllocatedBlock(i);
        }

        disk.addFile(file);
        log("Allocated file '" + name + "' of size " + size + " from Block " + bestStart + " to " + (bestStart + size - 1) + ".");
        return true;
    }

    @Override
    protected void deleteFile(String name) {
        FileRecord file = disk.getFile(name);
        if (file == null) return;

        Block[] blocks = disk.getBlocks();
        for (int i : file.getAllocatedBlocks()) {
            blocks[i].reset();
        }

        disk.removeFile(name);
        log("Deleted file '" + name + "'. Freed " + file.getSize() + " blocks.");
    }
}
