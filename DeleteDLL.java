import java.util.*;

class DeleteDLL {
    private static class DLL {
        int val;
        DLL prev, next;
        DLL(int val) {
            this.val = val;
        }
    }

    private DLL head;

    // Insert at end
    private void insert(int val) {
        DLL newNode = new DLL(val);
        if (head == null) {
            head = newNode;
            return;
        }
        DLL curr = head;
        while (curr.next != null) {
            curr = curr.next;
        }
        curr.next = newNode;
        newNode.prev = curr;
    }

    // Display list
    private void display() {
        DLL curr = head;
        while (curr != null) {
            System.out.print(curr.val + " <-> ");
            curr = curr.next;
        }
        System.out.println("null");
    }

    // Delete all occurrences of a value
    private void deleteallocc(int val) {
        DLL curr = head;
        while (curr != null) {
            DLL nextNode = curr.next; // save next pointer before changing links

            if (curr.val == val) {
                if (curr.prev != null) {
                    curr.prev.next = curr.next;
                } else {
                    head = curr.next; // deleting head
                }
                if (curr.next != null) {
                    curr.next.prev = curr.prev;
                }
            }

            curr = nextNode; // move forward safely
        }
    }

    public static void main(String[] args) {
        DeleteDLL list = new DeleteDLL();
        list.insert(10);
        list.insert(20);
        list.insert(30);
        list.insert(20);
        list.insert(40);

        System.out.println("Original List:");
        list.display();

        System.out.println("After deleting all 20s:");
        list.deleteallocc(20);
        list.display();
    }
}