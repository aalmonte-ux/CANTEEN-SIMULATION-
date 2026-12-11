import java.time.*;

/** Kuya's Platter (1st floor): Mon-Thu, 20% senior/PWD discount, priority lane, table service, Foodpanda orders. */
public class KuyasPlatter extends Store {
    public KuyasPlatter() {
        super("Kuya's Platter", 1);
        days("Mon-Thu (closed Fri & Sat)", DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY);
        hours(LocalTime.of(5, 0), LocalTime.of(18, 30));
        paysWith(new Cash(), new GCash(), new Maya());
        discount(0.20);
        policy(new PriorityLanePolicy(IdRule.NOT_NEEDED_IF_OBVIOUS, Group.SENIOR, Group.PWD));
        prep(new CookedOnOrder(), new ReheatedAssembled());
        fulfillment(Fulfillment.TABLE_SERVICE);
    }
    /** A few Foodpanda orders per day, shown as background orders. */
    @Override public double deliveryRatePerMinute() { return 0.004; }
    @Override public String deliveryLabel() { return "Foodpanda"; }
}
