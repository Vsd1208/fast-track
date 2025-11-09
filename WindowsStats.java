import java.util.*;

class WindowsStats {
    static class Event {
        long timestamp;
        String userId;
        Event(long t, String u) { timestamp = t; userId = u; }
    }

    private final long windowMs;
    private final Queue<Event> queue = new LinkedList<>();
    private final Map<String, Integer> userCount = new HashMap<>();
    private int totalEvents = 0;

    public WindowsStats(int windowSeconds) {
        this.windowMs = windowSeconds * 1000L;
    }

    public void addEvent(long timestamp, String userId) {
        Event e = new Event(timestamp, userId);
        queue.add(e);
        userCount.put(userId, userCount.getOrDefault(userId, 0) + 1);
        totalEvents++;

        while (!queue.isEmpty() && queue.peek().timestamp <= timestamp - windowMs) {
            Event old = queue.poll();
            totalEvents--;
            String oldUser = old.userId;
            userCount.put(oldUser, userCount.get(oldUser) - 1);
            if (userCount.get(oldUser) == 0) userCount.remove(oldUser);
        }

        int uniqueUsers = userCount.size();
        long qps = (long) Math.floor((double) totalEvents / (windowMs / 1000.0));
        System.out.println(uniqueUsers + " " + qps);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int W = sc.nextInt();
        int n = sc.nextInt();
        WindowsStats sw = new WindowsStats(W);
        for (int i = 0; i < n; i++) {
            long t = sc.nextLong();
            String u = sc.next();
            sw.addEvent(t, u);
        }
    }
}