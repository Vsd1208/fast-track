import java.util.*;

class CheckLoop {
    private static class ListNode1 {
        int val;
        ListNode1 next;

        ListNode1(int val) {
            this.val = val;
            this.next = null;
        }
    }

    private ListNode1 head;

    public void insert(int val) {
        ListNode1 newNode = new ListNode1(val);
        if (head == null) {
            head = newNode;
        } else {
            ListNode1 current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
    }

    public void insertAtPosition(int val, int position) {
        ListNode1 newNode = new ListNode1(val);
        if (position == 0) {
            newNode.next = head;
            head = newNode;
            return;
        }

        ListNode1 current = head;
        for (int i = 0; i < position - 1 && current != null; i++) {
            current = current.next;
        }

        if (current != null) {
            newNode.next = current.next;
            current.next = newNode;
        } else {
            System.out.println("Position out of bounds");
        }
    }

    public void display() {
        ListNode1 current = head;
        while (current != null) {
            System.out.print(current.val + " -> ");
            current = current.next;
        }
        System.out.println("null");
    }

    private void checkLoop(ListNode1 head) {
        ListNode1 slow = head;
        ListNode1 fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                System.out.println("Loop detected");
                return;
            }
        }
        System.out.println("No loop detected");
    }

    public static void main(String[] args) {
        CheckLoop list = new CheckLoop();
        list.insert(10);
        list.insert(20);
        list.insert(30);
        list.insertAtPosition(15, 1);
        list.insertAtPosition(5, 0);
        list.insertAtPosition(40, 10);
        list.checkLoop(list.head);
    }
}
