import java.time.*;

/** Flavorful Fiesta (2nd floor): daily, written orders, PWD/faculty priority, immediate handover. */
public class FlavorfulFiesta extends Store {
    public FlavorfulFiesta() {
        super("Flavorful Fiesta", 2);
        days("Daily", DayOfWeek.values());
        hours(LocalTime.of(4, 0), LocalTime.of(18, 0));
        written(true);
        paysWith(new Cash(), new GCash());
        policy(new PriorityLanePolicy(IdRule.REQUIRED, Group.PWD, Group.FACULTY));
        prep(new CookedOnOrder());
        fulfillment(Fulfillment.IMMEDIATE);
        tbc("ID requirement depends on store policy (assumed: PWD ID required)");
    }
}
