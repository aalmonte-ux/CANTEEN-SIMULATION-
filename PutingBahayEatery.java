import java.time.*;

/** Puting Bahay Eatery (3rd floor): Mon-Fri, always freshly cooked, low customer volume. */
public class PutingBahayEatery extends Store {
    public PutingBahayEatery() {
        super("Puting Bahay Eatery", 3);
        days("Mon-Fri", DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
        hours(LocalTime.of(6, 0), LocalTime.of(17, 30));
        paysWith(new Cash(), new GCash(), new Maya());
        traffic(0.3);
        prep(new CookedOnOrder());
        fulfillment(Fulfillment.WAIT);
    }
}
