/** Abstract payment type. Subclasses: Cash, GCash, Maya. */
public abstract class PaymentMethod {
    public record Result(boolean ok, String message, double change) {}

    public abstract String getName();

    /** Digital default: balance must cover the total. */
    public Result pay(Customer c, double total, double tendered) {
        if (c.getBalance(getName()) < total) return new Result(false, "Insufficient " + getName() + " balance.", 0);
        c.deduct(getName(), total);
        return new Result(true, "Paid via " + getName() + ".", 0);
    }
    @Override public boolean equals(Object o) { return o instanceof PaymentMethod p && p.getName().equals(getName()); }
    @Override public int hashCode() { return getName().hashCode(); }
    @Override public String toString() { return getName(); }
}
class Cash extends PaymentMethod {
    public String getName() { return "Cash"; }
    @Override public Result pay(Customer c, double total, double tendered) {
        if (c.getBalance("Cash") < total) return new Result(false, "Insufficient cash balance.", 0);
        if (tendered < total) return new Result(false, "Amount tendered is less than the total.", 0);
        if (tendered > c.getBalance("Cash")) return new Result(false, "Amount tendered exceeds your cash balance.", 0);
        c.deduct("Cash", total);
        return new Result(true, "Paid in cash.", tendered - total);
    }
}
class GCash extends PaymentMethod { public String getName() { return "GCash"; } }
class Maya extends PaymentMethod { public String getName() { return "Maya"; } }
