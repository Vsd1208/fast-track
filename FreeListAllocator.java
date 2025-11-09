import java.util.*;

class FreeListAllocator {
    class Block {
        int start, size;
        Block next;

        Block(int s, int sz) {
            start = s;
            size = sz;
        }
    }

    private Block head; // Head of free list
    private int heapSize;

    public FreeListAllocator(int n) {
        heapSize = n;
        head = new Block(0, n); // Initially one big free block
    }

    public int malloc(int size) {
        Block prev = null, curr = head;
        while (curr != null) {
            if (curr.size >= size) {
                int allocStart = curr.start;
                curr.start += size;
                curr.size -= size;

                if (curr.size == 0) {
                    if (prev == null)
                        head = curr.next;
                    else
                        prev.next = curr.next;
                }
                return allocStart;
            }
            prev = curr;
            curr = curr.next;
        }
        return -1; // No space
    }

    public void free(int ptr, int size) {
        Block newBlock = new Block(ptr, size);
        if (head == null || ptr < head.start) {
            newBlock.next = head;
            head = newBlock;
        } else {
            Block curr = head;
            while (curr.next != null && curr.next.start < ptr)
                curr = curr.next;
            newBlock.next = curr.next;
            curr.next = newBlock;
        }
        mergeBlocks();
    }

    private void mergeBlocks() {
        Block curr = head;
        while (curr != null && curr.next != null) {
            if (curr.start + curr.size == curr.next.start) {
                curr.size += curr.next.size;
                curr.next = curr.next.next;
            } else {
                curr = curr.next;
            }
        }
    }

    public List<int[]> freeList() {
        List<int[]> list = new ArrayList<>();
        Block curr = head;
        while (curr != null) {
            list.add(new int[] { curr.start, curr.size });
            curr = curr.next;
        }
        return list;
    }

    public static void main(String[] args) {
        FreeListAllocator mm = new FreeListAllocator(20);
        System.out.println("Initial Free List: " + mm.freeListToString());
        int a = mm.malloc(5);
        int b = mm.malloc(8);
        System.out.println("After malloc(5) & malloc(8): " + mm.freeListToString());

        mm.free(a, 5);
        System.out.println("After free(5): " + mm.freeListToString());

        mm.free(b, 8);
        System.out.println("After free(8): " + mm.freeListToString());
    }

    private String freeListToString() {
        StringBuilder sb = new StringBuilder("[");
        for (int[] blk : freeList())
            sb.append(Arrays.toString(blk)).append(" ");
        return sb.append("]").toString();
    }
}