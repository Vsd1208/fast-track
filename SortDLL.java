import java.util.*;

class SortDLL {
    private static class DLL {
        int val;
        DLL prev, next;

        DLL(int val) {
            this.val = val;
        }
    }

    private DLL head;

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

    private void display() {
        DLL curr = head;
        while (curr != null) {
            System.out.print(curr.val + " <-> ");
            curr = curr.next;
        }
        System.out.println("null");
    }

    private void sortdll() {
        if (head == null || head.next == null) {
            return;
        }

        DLL curr = head;
        while (curr != null) {
            DLL index = curr.next;
            while (index != null) {
                if (curr.val > index.val) {
                    int temp = curr.val;
                    curr.val = index.val;
                    index.val = temp;
                }
                index = index.next;
            }
            curr = curr.next;
        }
    }

    public static void main(String[] args) {
        SortDLL list = new SortDLL();
        list.insert(40);
        list.insert(10);
        list.insert(30);
        list.insert(20);
        list.insert(50);
        System.out.println("Original List:");
        list.display();
        list.sortdll();
        System.out.println("Sorted List:");
        list.display();
    }
}