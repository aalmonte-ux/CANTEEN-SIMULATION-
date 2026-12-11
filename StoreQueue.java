import java.time.*;
import java.util.*;
import java.util.function.Consumer;

/** A store's regular and priority queues. Positions and times are internal tracking only (no formal queue numbers). */
public class StoreQueue {
    public static class QueueEntry {
        final String label; final boolean priority; final LocalDateTime enqueuedAt; final int serviceSeconds; final Order order;
        LocalDateTime startAt, endAt; boolean served;
        QueueEntry(String label, boolean priority, LocalDateTime at, int serviceSeconds, Order order) {
            this.label = label; this.priority = priority; this.enqueuedAt = at; this.serviceSeconds = serviceSeconds; this.order = order;
        }
        public boolean isBeingServed() { return startAt != null && !served; }
        public boolean isServed() { return served; }
    }

    private final Deque<QueueEntry> priorityQ = new ArrayDeque<>();
    private final Deque<QueueEntry> regularQ = new ArrayDeque<>();
    private QueueEntry serving;
    private LocalDateTime lastFree;
    private Consumer<QueueEntry> onServed = e -> {};

    public void setOnServed(Consumer<QueueEntry> c) { onServed = c; }

    public QueueEntry add(String label, boolean priority, LocalDateTime now, int serviceSeconds, Order order) {
        QueueEntry e = new QueueEntry(label, priority, now, serviceSeconds, order);
        (priority ? priorityQ : regularQ).addLast(e);
        return e;
    }
    public void remove(QueueEntry e) { priorityQ.remove(e); regularQ.remove(e); if (serving == e) serving = null; }

    /** Customers waiting (not counting the one being served). */
    public int waiting() { return priorityQ.size() + regularQ.size(); }
    /** 1-based position; 0 if being served; -1 if not in line. */
    public int positionOf(QueueEntry e) {
        if (e == serving) return 0;
        int i = 1;
        for (QueueEntry x : priorityQ) { if (x == e) return i; i++; }
        for (QueueEntry x : regularQ) { if (x == e) return i; i++; }
        return -1;
    }

    /** Serves customers one after another up to the given time (priority lane first). */
    public void advance(LocalDateTime now) {
        while (true) {
            if (serving != null) {
                if (now.isBefore(serving.endAt)) return;
                serving.served = true;
                lastFree = serving.endAt;
                onServed.accept(serving);
                serving = null;
            }
            QueueEntry next = !priorityQ.isEmpty() ? priorityQ.pollFirst() : regularQ.pollFirst();
            if (next == null) return;
            LocalDateTime start = (lastFree == null || next.enqueuedAt.isAfter(lastFree)) ? next.enqueuedAt : lastFree;
            next.startAt = start;
            next.endAt = start.plusSeconds(next.serviceSeconds);
            serving = next;
        }
    }
}
