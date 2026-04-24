import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LinkedPanel extends AllocationPanelBase {

    public LinkedPanel(int totalBlocks) {
        super(totalBlocks);
    }

    @Override
    protected boolean allocateFile(String name, int size) {
        if (size > disk.getFreeBlockCount()) {
            logError("Not enough free space overall for file '" + name + "'.");
            return false;
        }

        Block[] blocks = disk.getBlocks();
        List<Integer> freeBlockIndices = new ArrayList<>();
        
        for (int i = 0; i < blocks.length; i++) {
            if (blocks[i].isFree()) {
                freeBlockIndices.add(i);
            }
        }

        // Shuffle to demonstrate non-contiguous nature better
        Collections.shuffle(freeBlockIndices);

        FileRecord file = new FileRecord(name, size);
        int prevIndex = -1;

        for (int i = 0; i < size; i++) {
            int blockIndex = freeBlockIndices.get(i);
            Block b = blocks[blockIndex];
            
            b.setFree(false);
            b.setAllocatedFile(name);
            file.addAllocatedBlock(blockIndex);

            if (i == 0) {
                file.setStartBlock(blockIndex);
            } else {
                // Link previous block to this block
                blocks[prevIndex].setNextBlock(blockIndex);
                blocks[prevIndex].setDisplayLabel("->" + blockIndex);
            }
            prevIndex = blockIndex;
        }

        if (prevIndex != -1) {
            blocks[prevIndex].setNextBlock(-1); // End of file
            blocks[prevIndex].setDisplayLabel("END");
        }

        disk.addFile(file);
        
        StringBuilder path = new StringBuilder();
        for (int b : file.getAllocatedBlocks()) {
            path.append(b).append(" -> ");
        }
        path.append("END");

        log("Allocated file '" + name + "' of size " + size + ".");
        log("Path: " + path.toString());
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
