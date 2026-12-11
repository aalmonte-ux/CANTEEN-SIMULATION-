import java.time.*;

/** MRD Food Stall (3rd floor): strictly first come, first served, prepared food displayed. */
public class MrdFoodStall extends Store {
    public MrdFoodStall() {
        super("MRD Food Stall", 3);
        days("Weekdays (sometimes Sat; closed Sun)", DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
        hours(LocalTime.of(7, 0), LocalTime.of(17, 0));
        paysWith(new Cash(), new GCash());
        prep(new ReadyToServe());
        fulfillment(Fulfillment.WAIT);
        tbc("Operating hours not specified in the interview notes");
    }
}
