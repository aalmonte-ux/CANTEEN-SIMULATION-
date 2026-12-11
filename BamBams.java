import java.time.*;

/** Bam Bam's (1st floor): GCash only, no priority lane, may stay open ~30 minutes past 7:00 PM. */
public class BamBams extends Store {
    public BamBams() {
        super("Bam Bam's", 1);
        days("Regular school days (Mon-Fri)", DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
        hours(LocalTime.of(8, 0), LocalTime.of(19, 0));
        extension(30);
        paysWith(new GCash());
        prep(new CookedOnOrder(), new ReadyToServe());
        fulfillment(Fulfillment.WAIT);
    }
}
