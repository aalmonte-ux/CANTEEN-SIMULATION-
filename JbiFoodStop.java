import java.time.*;

/** JBI Food Stop (1st floor): senior citizen and faculty priority, no ID needed; transfers paid from GCash/Maya. */
public class JbiFoodStop extends Store {
    public JbiFoodStop() {
        super("JBI Food Stop", 1);
        days("Mon-Sat", DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
        hours(LocalTime.of(6, 0), LocalTime.of(18, 0));
        paysWith(new Cash(), new GCash(), new Maya());          // Maya stands in for bank/digital transfer
        policy(new PriorityLanePolicy(IdRule.NONE, Group.SENIOR, Group.FACULTY));
        prep(new ReadyToServe());
        fulfillment(Fulfillment.WAIT);
    }
}
