import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Store {
    public enum Fulfillment {
        IMMEDIATE("Handed over immediately", "Counter"),
        WAIT("Customer waits for the order", "Counter"),
        CALLED("Called when ready", "Counter (you will be called)"),
        TABLE_SERVICE("Waits, or table service for slow items", "Counter / your table");
        final String label, claimAt;
        Fulfillment(String l, String c) { label = l; claimAt = c; }
    }
    /** Special closures such as holidays (configurable). */
    public static final Set<LocalDate> HOLIDAYS = new HashSet<>();
    private static final DateTimeFormatter T = DateTimeFormatter.ofPattern("h:mm a");

    private final String name; private final int floor;
    private Set<DayOfWeek> days = EnumSet.allOf(DayOfWeek.class); private String daysLabel = "Daily";
    private LocalTime opens = LocalTime.of(7, 0), closes = LocalTime.of(17, 0);
    private int extensionMinutes;
    private boolean written;
    private final List<PaymentMethod> payments = new ArrayList<>();
    private double discountRate;                                   // for eligible senior citizens / PWDs
    private PriorityPolicy policy = new FirstComeFirstServed();
    private final List<PreparationMethod> prep = new ArrayList<>();
    private Fulfillment fulfillment = Fulfillment.WAIT;
    private double trafficWeight = 1.0;
    private final List<MenuItem> menu = new ArrayList<>();
    private final StoreQueue queue = new StoreQueue();
    private final Random rng = new Random(7);
    private final List<String> notes = new ArrayList<>();           // "to be confirmed" flags

    // statistics for performance measures
    private int served; private long totalWaitSec, maxWaitSec;

    public Store(String name, int floor) {
        this.name = name; this.floor = floor;
        queue.setOnServed(this::handleServed);
    }
    // ---- fluent configuration ----
    public Store days(String label, DayOfWeek... d) { daysLabel = label; days = EnumSet.copyOf(Arrays.asList(d)); return this; }
    public Store hours(LocalTime o, LocalTime c) { opens = o; closes = c; return this; }
    public Store extension(int minutes) { extensionMinutes = minutes; return this; }
    public Store written(boolean w) { written = w; return this; }
    public Store paysWith(PaymentMethod... m) { payments.addAll(Arrays.asList(m)); return this; }
    public Store discount(double rate) { discountRate = rate; return this; }
    public Store policy(PriorityPolicy p) { policy = p; return this; }
    public Store prep(PreparationMethod... p) { prep.addAll(Arrays.asList(p)); return this; }
    public Store fulfillment(Fulfillment f) { fulfillment = f; return this; }
    public Store traffic(double w) { trafficWeight = w; return this; }
    public Store menu(MenuItem... m) { menu.addAll(Arrays.asList(m)); return this; }
    public Store tbc(String note) { notes.add(note); return this; }

    // ---- availability ----
    public boolean isOpen(LocalDateTime now) {
        if (HOLIDAYS.contains(now.toLocalDate()) || !days.contains(now.getDayOfWeek())) return false;
        LocalTime t = now.toLocalTime();
        return !t.isBefore(opens) && t.isBefore(closes.plusMinutes(extensionMinutes));
    }
    public double discountFor(Customer c) { return (discountRate > 0 && (c.isSenior() || c.isPwd())) ? discountRate : 0; }
    public boolean accepts(PaymentMethod m) { return payments.contains(m); }

    // ---- queue ----
    public StoreQueue.QueueEntry enqueue(String label, boolean priority, LocalDateTime now, Order order) {
        int seconds = 60 + rng.nextInt(121);                      // 1-3 min service time (assumption)
        return queue.add(label, priority, now, seconds, order);
    }
    private void handleServed(StoreQueue.QueueEntry e) {
        long wait = Duration.between(e.enqueuedAt, e.startAt).getSeconds();
        served++; totalWaitSec += wait; maxWaitSec = Math.max(maxWaitSec, wait);
        if (e.order != null && !e.order.isDeliveryOrder())
            e.order.onServed(e.endAt, fulfillment == Fulfillment.IMMEDIATE ? 0 : prep.get(rng.nextInt(prep.size())).minutes(rng));
    }

    // ---- getters ----
    public String getName() { return name; }
    public int getFloor() { return floor; }
    public String getDaysLabel() { return daysLabel; }
    public String getHoursLabel() {
        String c = closes.format(T) + (extensionMinutes > 0 ? " (may extend ~" + extensionMinutes + " min)" : "");
        return opens.format(T) + " - " + c;
    }
    public boolean isWritten() { return written; }
    public List<PaymentMethod> getPayments() { return payments; }
    public PriorityPolicy getPolicy() { return policy; }
    public String getPrepLabel() { StringJoiner j = new StringJoiner(" / "); prep.forEach(p -> j.add(p.label())); return j.toString(); }
    public Fulfillment getFulfillment() { return fulfillment; }
    public double getDiscountRate() { return discountRate; }
    public double getTrafficWeight() { return trafficWeight; }
    /** Chance per open minute of a background delivery order (e.g. Foodpanda). Stores with delivery override this. */
    public double deliveryRatePerMinute() { return 0; }
    public String deliveryLabel() { return "Delivery"; }
    public List<MenuItem> getMenu() { return menu; }
    public StoreQueue getQueue() { return queue; }
    public List<String> getNotes() { return notes; }
    public int getServed() { return served; }
    public double avgWaitMinutes() { return served == 0 ? 0 : totalWaitSec / 60.0 / served; }
    public double maxWaitMinutes() { return maxWaitSec / 60.0; }
}
