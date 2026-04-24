import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class IndexedPanel extends AllocationPanelBase {

    public IndexedPanel(int totalBlocks) {
        super(totalBlocks);
    }

    @Override
    protected boolean allocateFile(String name, int size) {
        // Size blocks for data + 1 block for the index table
        int requiredBlocks = size + 1;
        
        if (requiredBlocks > disk.getFreeBlockCount()) {
            logError("Not enough free space overall for file '" + name + "'. Required " + requiredBlocks + " blocks (including index).");
            return false;
        }

        Block[] blocks = disk.getBlocks();
        List<Integer> freeBlockIndices = new ArrayList<>();
        
        for (int i = 0; i < blocks.length; i++) {
            if (blocks[i].isFree()) {
                freeBlockIndices.add(i);
            }
        }

        Collections.shuffle(freeBlockIndices);

        // First grabbed block will be the index block
        int indexBlockId = freeBlockIndices.get(0);
        Block indexBlock = blocks[indexBlockId];
        indexBlock.setFree(false);
        indexBlock.setIndexBlock(true);
        indexBlock.setAllocatedFile(name);
        indexBlock.setDisplayLabel("IDX");

        FileRecord file = new FileRecord(name, size);
        file.setStartBlock(indexBlockId);
        file.addAllocatedBlock(indexBlockId);

        StringBuilder dataBlocksStr = new StringBuilder();

        // The remaining size blocks will be data blocks
        for (int i = 1; i <= size; i++) {
            int dataBlockId = freeBlockIndices.get(i);
            Block dataBlock = blocks[dataBlockId];
            
            dataBlock.setFree(false);
            dataBlock.setAllocatedFile(name);
            file.addAllocatedBlock(dataBlockId);

            dataBlocksStr.append(dataBlockId).append(" ");
        }

        disk.addFile(file);
        
        log("Allocated file '" + name + "' of size " + size + ".");
        log("Index Block: " + indexBlockId + " | Pointers: [ " + dataBlocksStr.toString().trim() + " ]");
        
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
        log("Deleted file '" + name + "'. Freed " + file.getAllocatedBlocks().size() + " blocks.");
    }
}
