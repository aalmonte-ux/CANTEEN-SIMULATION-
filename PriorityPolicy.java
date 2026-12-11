import java.util.*;

public interface PriorityPolicy {
    boolean isPriority(Customer c);
    boolean hasPriorityLane();
    String describe();
    /** What the ID check concluded, for display. */
    default String idCheck(Customer c) { return "Not applicable"; }
}
enum Group { PWD, SENIOR, FACULTY }
enum IdRule {
    REQUIRED("ID required"), NOT_NEEDED_IF_OBVIOUS("No ID needed if need is visibly obvious"), NONE("No ID required");
    final String label;
    IdRule(String l) { label = l; }
}
class PriorityLanePolicy implements PriorityPolicy {
    private final Set<Group> groups;
    private final IdRule rule;
    PriorityLanePolicy(IdRule rule, Group... g) { this.rule = rule; this.groups = EnumSet.copyOf(Arrays.asList(g)); }
    public IdRule getRule() { return rule; }
    private boolean idOk(boolean hasId) { return rule != IdRule.REQUIRED || hasId; }
    public boolean isPriority(Customer c) {
        return (groups.contains(Group.FACULTY) && c.isFaculty())
            || (groups.contains(Group.PWD) && c.isPwd() && idOk(c.hasPwdId()))
            || (groups.contains(Group.SENIOR) && c.isSenior() && idOk(c.hasSeniorId()));
    }
    public boolean hasPriorityLane() { return true; }
    public String describe() { return groups + " priority | " + rule.label; }
    @Override public String idCheck(Customer c) {
        boolean needs = (groups.contains(Group.PWD) && c.isPwd()) || (groups.contains(Group.SENIOR) && c.isSenior());
        if (!needs) return "Not applicable";
        if (rule != IdRule.REQUIRED) return rule.label;
        boolean ok = (!c.isPwd() || c.hasPwdId()) && (!c.isSenior() || c.hasSeniorId());
        return ok ? "VERIFIED" : "ID MISSING (regular queue)";
    }
}
class FirstComeFirstServed implements PriorityPolicy {
    public boolean isPriority(Customer c) { return false; }
    public boolean hasPriorityLane() { return false; }
    public String describe() { return "No priority lane (first come, first served)"; }
}
