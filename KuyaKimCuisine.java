import java.time.*;

/** Kuya Kim Cuisine (2nd floor): written orders, priority lane for PWDs (ID required) and faculty. */
public class KuyaKimCuisine extends Store {
    public KuyaKimCuisine() {
        super("Kuya Kim Cuisine", 2);
        days("Mon-Sat (to be confirmed)", DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
        hours(LocalTime.of(7, 0), LocalTime.of(17, 0));
        written(true);
        paysWith(new Cash(), new GCash());
        policy(new PriorityLanePolicy(IdRule.REQUIRED, Group.PWD, Group.FACULTY));
        prep(new CookedOnOrder());
        fulfillment(Fulfillment.WAIT);
        tbc("Operating days not specified in the interview notes");
    }
}
