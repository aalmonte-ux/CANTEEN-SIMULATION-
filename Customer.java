import java.time.LocalDateTime;
import java.util.*;

/** Abstract customer. Subclasses: Student, Faculty, OtherCustomer. Classification is never changed by a store's queue arrangement. */
public abstract class Customer {
    private final String name;
    private boolean pwd, pwdId, senior, seniorId;
    private final Map<String, Double> balances = new LinkedHashMap<>();
    private int floor = 0;
    private String location = "Canteen Entrance";
    private Table table;
    private int tableParty;
    private LocalDateTime entered;
    private final List<Order> orders = new ArrayList<>();
    private final List<Transaction> transactions = new ArrayList<>();

    protected Customer(String name) {
        this.name = name;
        balances.put("Cash", 0.0); balances.put("GCash", 0.0); balances.put("Maya", 0.0);
    }
    public abstract String getType();
    public boolean isFaculty() { return false; }

    public String getName() { return name; }
    public boolean isPwd() { return pwd; }
    public boolean hasPwdId() { return pwdId; }
    public boolean isSenior() { return senior; }
    public boolean hasSeniorId() { return seniorId; }
    public void setPwd(boolean pwd, boolean id) { this.pwd = pwd; this.pwdId = pwd && id; }
    public void setSenior(boolean s, boolean id) { this.senior = s; this.seniorId = s && id; }

    public double getBalance(String method) { return balances.getOrDefault(method, 0.0); }
    public void setBalance(String method, double v) { balances.put(method, v); }
    public void deduct(String method, double v) { balances.put(method, getBalance(method) - v); }
    public double totalBalance() { return balances.values().stream().mapToDouble(Double::doubleValue).sum(); }

    public int getFloor() { return floor; }
    public String getLocation() { return location; }
    public void moveTo(int floor, String location) { this.floor = floor; this.location = location; }
    public Table getTable() { return table; }
    public int getTableParty() { return tableParty; }
    public void sit(Table t, int party) { this.table = t; this.tableParty = party; }
    public void leaveTable() { if (table != null) table.release(tableParty); table = null; tableParty = 0; }
    public LocalDateTime getEntered() { return entered; }
    public void setEntered(LocalDateTime t) { entered = t; }
    public List<Order> getOrders() { return orders; }
    public List<Transaction> getTransactions() { return transactions; }
}
class Student extends Customer {
    Student(String name) { super(name); }
    public String getType() { return "Student"; }
}
class Faculty extends Customer {
    Faculty(String name) { super(name); }
    public String getType() { return "Faculty"; }
    @Override public boolean isFaculty() { return true; }
}
/** Employees (staff) and other visitors. */
class OtherCustomer extends Customer {
    private final String label;
    OtherCustomer(String name, String label) { super(name); this.label = label; }
    public String getType() { return label; }
}
