import java.util.*;

class ListNode {
    int val;
    ListNode next;

    ListNode(int v) {
        val = v;
    }
}

public class PlaylistManager {
    ListNode head;

    private void addSong(int songID) {
        ListNode newnode = new ListNode(songID);
        if (head == null)
            head = newnode;
        else {
            ListNode temp = head;
            while (temp.next != null) {
                temp = temp.next;
            }
            temp.next = newnode;
        }
    }

    private void addafter(int afterID, int songID) {
        ListNode newnode = new ListNode(songID);
        if (head == null)
            return;
        ListNode temp = head;
        while (temp != null && temp.val != afterID) {
            temp = temp.next;
        }
        if (temp != null) {
            newnode.next = temp.next;
            temp.next = newnode;
        }
    }

    private void deletedup() {
    if (head == null) return;
    ListNode temp = head;
    while (temp != null && temp.next != null) {
        if (temp.val == temp.next.val) {
            temp.next = temp.next.next;
            } else {
            temp = temp.next;
            }
        }
    }

    private ListNode reverse_k(ListNode head, int k) {
    ListNode curr = head;
    ListNode prev = null;
    ListNode next = null;
    int count = 0;
    while (count < k && curr != null) {
        next = curr.next;
        curr.next = prev;
        prev = curr;
        curr = next;
        count++;
    }
    if (next != null)
        head.next = reverse_k(next, k);
    return prev;
    }

    private void showPlaylist() {
        ListNode temp = head;
        while (temp != null) {
            System.out.print(temp.val + " ");
            temp = temp.next;
        }
        System.out.println();
    }

    private void removeSong(int songId) {
        if (head == null)
            return;
        if (head.val == songId) {
            head = head.next;
            return;
        } else {
            ListNode temp = head;
            while (temp.next != null && temp.next.val != songID) {
                temp = temp.next;
            }
            if (temp.next != null) {
                temp.next = temp.next.next;
            }
        }
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        Playlist playlist = new Playlist();
        for (int i = 0; i < n; i++) {
            String command = sc.next();
            if (command.equals("ADD")) {
                int songId = sc.nextInt();
                playlist.addSong(songId);
            } else if (command.equals("DELETE")) {
                int songId = sc.nextInt();
                playlist.removeSong(songId);
            } else if (command.equals("PRINT")) {
                playlist.showPlaylist();
            } else if (command.equals("ADD_AFTER")) {
                int afterId = sc.nextInt();
                int songId = sc.nextInt();
                playlist.addafter(afterId, songId);
            } else if (command.equals("DEDUP")) {
                playlist.deletedup();
            } else if (command.equals("REVERSE_K")) {
                int k = sc.nextInt();
                head=playlist.reverse_k(head,k);
            }
        }
        sc.close();
    }
}