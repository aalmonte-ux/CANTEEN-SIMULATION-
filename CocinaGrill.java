import java.time.*;

/** Cocina Grill and Restaurant (3rd floor): freshly cooked, customer is called when a longer order is ready. */
public class CocinaGrill extends Store {
    public CocinaGrill() {
        super("Cocina Grill and Restaurant", 3);
        days("Daily (Sunday to be confirmed)", DayOfWeek.values());
        hours(LocalTime.of(6, 0), LocalTime.of(18, 0));
        paysWith(new Cash(), new GCash());
        prep(new CookedOnOrder());
        fulfillment(Fulfillment.CALLED);
        tbc("Sunday open/closed not confirmed");
    }
}
