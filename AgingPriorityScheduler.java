import java.util.*;
import java.util.function.Supplier;

public class AgingPriorityScheduler {

    public static class Slice {
        public final int id;
        public final long start;
        public final long end;

        public Slice(int id, long start, long end) {
            this.id = id;
            this.start = start;
            this.end = end;
        }

        @Override
        public String toString() {
            return "Slice(id=" + id + ", start=" + start + ", end=" + end + ")";
        }
    }

    public static class SchedResult {
        public final List<Slice> slices;
        public final long[][] metrics;
        public final long maxLateness;
        public final double avgWT;
        public final long fairness;

        public SchedResult(List<Slice> slices, long[][] metrics, long maxLateness, double avgWT, long fairness) {
            this.slices = slices;
            this.metrics = metrics;
            this.maxLateness = maxLateness;
            this.avgWT = avgWT;
            this.fairness = fairness;
        }
    }

    private static class Node {
        int jobIndex;
        Node prev, next;

        Node(int jobIndex) {
            this.jobIndex = jobIndex;
        }
    }

    private static class DList {
        Node head, tail;

        boolean isEmpty() {
            return head == null;
        }

        void addLast(Node n) {
            n.prev = n.next = null;
            if (tail == null) {
                head = tail = n;
            } else {
                tail.next = n;
                n.prev = tail;
                tail = n;
            }
        }

        Node removeFirst() {
            if (head == null)
                return null;
            Node r = head;
            if (head == tail)
                head = tail = null;
            else {
                head = head.next;
                head.prev = null;
            }
            r.next = r.prev = null;
            return r;
        }

        void remove(Node n) {
            if (n == null)
                return;
            if (n.prev != null)
                n.prev.next = n.next;
            else
                head = n.next;
            if (n.next != null)
                n.next.prev = n.prev;
            else
                tail = n.prev;
            n.prev = n.next = null;
        }
    }

    private static class AgingEvent implements Comparable<AgingEvent> {
        long time;
        int jobIndex;

        AgingEvent(long time, int jobIndex) {
            this.time = time;
            this.jobIndex = jobIndex;
        }

        public int compareTo(AgingEvent o) {
            if (this.time < o.time)
                return -1;
            if (this.time > o.time)
                return 1;
            return Integer.compare(this.jobIndex, o.jobIndex);
        }
    }

    public static SchedResult schedule(int[] id, long[] arrival, long[] duration, int[] basePri,
            long[] deadline, long q, long A, int K) {
        final int n = id.length;
        long[] remaining = new long[n];
        int[] curEffPri = new int[n];
        long[] completionTime = new long[n];
        boolean[] completed = new boolean[n];
        Node[] nodeRef = new Node[n];
        long[] nextAgingTime = new long[n];
        boolean[] enqueued = new boolean[n];

        for (int i = 0; i < n; ++i) {
            remaining[i] = duration[i];
            curEffPri[i] = Math.max(1, Math.min(K, basePri[i]));
            completionTime[i] = -1;
            nextAgingTime[i] = -1;
            enqueued[i] = false;
            completed[i] = false;
        }

        DList[] queues = new DList[K + 1];
        for (int p = 1; p <= K; ++p)
            queues[p] = new DList();

        PriorityQueue<AgingEvent> agingHeap = new PriorityQueue<>();
        List<Slice> slices = new ArrayList<>(Math.max(128, n * 2));
        int nextArrivalIndex = 0;
        long time = 0;

        class Enq {
            void add(int i, long enqTime) {
                if (completed[i])
                    return;
                int p = curEffPri[i];
                Node nd = new Node(i);
                queues[p].addLast(nd);
                nodeRef[i] = nd;
                enqueued[i] = true;
                if (A <= 0) {
                    curEffPri[i] = K;
                    nextAgingTime[i] = enqTime;
                } else {
                    nextAgingTime[i] = enqTime + A;
                    agingHeap.add(new AgingEvent(nextAgingTime[i], i));
                }
            }
        }
        Enq enq = new Enq();

        final Supplier<Boolean> hasReady = () -> {
            for (int p = K; p >= 1; --p)
                if (!queues[p].isEmpty())
                    return true;
            return false;
        };

        int completedCount = 0;
        while (completedCount < n) {
            if (!hasReady.get()) {
                if (nextArrivalIndex < n) {
                    time = Math.max(time, arrival[nextArrivalIndex]);
                    while (nextArrivalIndex < n && arrival[nextArrivalIndex] <= time) {
                        int i = nextArrivalIndex;
                        curEffPri[i] = Math.max(1, Math.min(K, basePri[i]));
                        enq.add(i, arrival[i]);
                        nextArrivalIndex++;
                    }
                    while (!agingHeap.isEmpty() && agingHeap.peek().time <= time) {
                        AgingEvent ev = agingHeap.poll();
                        int j = ev.jobIndex;
                        if (!enqueued[j] || completed[j])
                            continue;
                        int curP = curEffPri[j];
                        if (curP >= K)
                            continue;
                        Node nd = nodeRef[j];
                        if (nd == null)
                            continue;
                        queues[curP].remove(nd);
                        curEffPri[j] = curP + 1;
                        queues[curEffPri[j]].addLast(nd);
                        if (curEffPri[j] < K && A > 0) {
                            nextAgingTime[j] = ev.time + A;
                            agingHeap.add(new AgingEvent(nextAgingTime[j], j));
                        } else {
                            nextAgingTime[j] = -1;
                        }
                    }
                } else {
                    boolean anyEnq = false;
                    for (int p = 1; p <= K; ++p)
                        if (!queues[p].isEmpty()) {
                            anyEnq = true;
                            break;
                        }
                    if (!anyEnq)
                        break;
                }
            }

            while (!agingHeap.isEmpty() && agingHeap.peek().time <= time) {
                AgingEvent ev = agingHeap.poll();
                int j = ev.jobIndex;
                if (!enqueued[j] || completed[j])
                    continue;
                int curP = curEffPri[j];
                if (curP >= K)
                    continue;
                Node nd = nodeRef[j];
                if (nd == null)
                    continue;
                queues[curP].remove(nd);
                curEffPri[j] = curP + 1;
                queues[curEffPri[j]].addLast(nd);
                if (curEffPri[j] < K && A > 0) {
                    nextAgingTime[j] = ev.time + A;
                    agingHeap.add(new AgingEvent(nextAgingTime[j], j));
                } else {
                    nextAgingTime[j] = -1;
                }
            }

            int pickP = -1;
            for (int p = K; p >= 1; --p)
                if (!queues[p].isEmpty()) {
                    pickP = p;
                    break;
                }
            if (pickP == -1)
                continue;

            Node curNode = queues[pickP].removeFirst();
            int ji = curNode.jobIndex;
            nodeRef[ji] = null;
            enqueued[ji] = false;

            long runLen = Math.min(q, remaining[ji]);
            long start = time;
            long end = time + runLen;
            slices.add(new Slice(id[ji], start, end));
            time = end;
            remaining[ji] -= runLen;

            while (nextArrivalIndex < n && arrival[nextArrivalIndex] <= time) {
                int i = nextArrivalIndex;
                curEffPri[i] = Math.max(1, Math.min(K, basePri[i]));
                enq.add(i, arrival[i]);
                nextArrivalIndex++;
            }

            if (remaining[ji] == 0) {
                completionTime[ji] = time;
                completed[ji] = true;
                completedCount++;
                nextAgingTime[ji] = -1;
            } else {
                curEffPri[ji] = Math.min(K, Math.max(1, curEffPri[ji]));
                enq.add(ji, time);
            }

            while (!agingHeap.isEmpty() && agingHeap.peek().time <= time) {
                AgingEvent ev = agingHeap.poll();
                int j = ev.jobIndex;
                if (!enqueued[j] || completed[j])
                    continue;
                int curP = curEffPri[j];
                if (curP >= K)
                    continue;
                Node nd = nodeRef[j];
                if (nd == null)
                    continue;
                queues[curP].remove(nd);
                curEffPri[j] = curP + 1;
                queues[curEffPri[j]].addLast(nd);
                if (curEffPri[j] < K && A > 0) {
                    nextAgingTime[j] = ev.time + A;
                    agingHeap.add(new AgingEvent(nextAgingTime[j], j));
                } else {
                    nextAgingTime[j] = -1;
                }
            }
        }

        long[][] metrics = new long[n][4];
        long maxLateness = 0;
        long sumWT = 0;
        long maxWT = Long.MIN_VALUE;
        long minWT = Long.MAX_VALUE;
        for (int i = 0; i < n; ++i) {
            long ct = completionTime[i];
            if (ct < 0)
                ct = time;
            long tat = ct - arrival[i];
            long wt = tat - duration[i];
            long lateness = Math.max(0L, ct - deadline[i]);
            metrics[i][0] = ct;
            metrics[i][1] = tat;
            metrics[i][2] = wt;
            metrics[i][3] = lateness;
            maxLateness = Math.max(maxLateness, lateness);
            sumWT += wt;
            maxWT = Math.max(maxWT, wt);
            minWT = Math.min(minWT, wt);
        }
        double avgWT = n > 0 ? ((double) sumWT) / n : 0.0;
        long fairness = (n > 0) ? (maxWT - minWT) : 0;

        return new SchedResult(slices, metrics, maxLateness, avgWT, fairness);
    }

    public static void main(String[] args) {
        int[] id = { 1, 2, 3 };
        long[] arrival = { 0, 2, 4 };
        long[] duration = { 5, 3, 2 };
        int[] basePri = { 1, 2, 1 };
        long[] deadline = { 10, 7, 8 };
        long q = 2;
        long A = 3;
        int K = 3;

        SchedResult res = schedule(id, arrival, duration, basePri, deadline, q, A, K);
        System.out.println("Slices:");
        for (Slice s : res.slices)
            System.out.println(s);
        System.out.println("Metrics (CT, TAT, WT, Lateness) per job index:");
        for (int i = 0; i < id.length; ++i) {
            System.out.println("job " + id[i] + ": " + Arrays.toString(res.metrics[i]));
        }
        System.out.println("maxLateness=" + res.maxLateness + " avgWT=" + res.avgWT + " fairness=" + res.fairness);
    }
}