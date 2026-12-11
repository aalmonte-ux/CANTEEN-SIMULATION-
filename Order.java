import java.time.LocalDateTime;
import java.util.*;

enum OrderStatus {
    RECEIVED("Order Received"), PAYMENT_CONFIRMED("Payment Confirmed"), PREPARING("Preparing"),
    READY("Ready for Claiming"), CLAIMED("Claimed"), COMPLETED("Completed");
    final String label;
    OrderStatus(String l) { label = l; }
}
record MenuItem(String name, double price) {}
record OrderItem(MenuItem item, int qty) { double subtotal() { return item.price() * qty; } }
record Transaction(String ref, Order order, double amount, String method, boolean success, LocalDateTime time) {}

public class Order {
    private final String ref;
    private final Store store;
    private final List<OrderItem> items = new ArrayList<>();
    private double subtotal, discount, total;
    private OrderStatus status = OrderStatus.RECEIVED;
    private PaymentMethod method;
    private boolean paid, delivery;
    private LocalDateTime createdAt, servedAt, readyAt;
    private StoreQueue.QueueEntry entry;

    public Order(String ref, Store store, LocalDateTime createdAt) { this.ref = ref; this.store = store; this.createdAt = createdAt; }

    public void addItem(MenuItem m, int qty) { items.add(new OrderItem(m, qty)); }
    public void clearItems() { items.clear(); }
    /** Subtotal, then discount for eligible customers (store-specific). */
    public void computeTotals(Customer c) {
        subtotal = items.stream().mapToDouble(OrderItem::subtotal).sum();
        discount = store.discountFor(c) * subtotal;
        total = subtotal - discount;
    }
    public void markPaid(PaymentMethod m) { paid = true; method = m; status = OrderStatus.PAYMENT_CONFIRMED; }
    /** Called by the store's queue when the order reaches the counter. */
    public void onServed(LocalDateTime at, int prepMinutes) { servedAt = at; readyAt = at.plusMinutes(prepMinutes); }
    public void claim() { if (status == OrderStatus.READY) status = OrderStatus.CLAIMED; }
    public void complete() { if (status == OrderStatus.CLAIMED) status = OrderStatus.COMPLETED; }

    /** Moves the status forward as the device clock advances. */
    public void refresh(LocalDateTime now) {
        if (!paid || status == OrderStatus.CLAIMED || status == OrderStatus.COMPLETED) return;
        if (entry == null || !entry.served) { status = OrderStatus.PAYMENT_CONFIRMED; return; }
        status = now.isBefore(readyAt) ? OrderStatus.PREPARING : OrderStatus.READY;
    }
    public boolean isUnclaimed() { return paid && status != OrderStatus.CLAIMED && status != OrderStatus.COMPLETED; }
    public int itemCount() { return items.stream().mapToInt(OrderItem::qty).sum(); }

    public String getRef() { return ref; }
    public Store getStore() { return store; }
    public List<OrderItem> getItems() { return items; }
    public double getSubtotal() { return subtotal; }
    public double getDiscount() { return discount; }
    public double getTotal() { return total; }
    public OrderStatus getStatus() { return status; }
    public PaymentMethod getMethod() { return method; }
    public boolean isPaid() { return paid; }
    public boolean isDeliveryOrder() { return delivery; }
    public void setDelivery(boolean d) { delivery = d; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public StoreQueue.QueueEntry getEntry() { return entry; }
    public void setEntry(StoreQueue.QueueEntry e) { entry = e; }
}
