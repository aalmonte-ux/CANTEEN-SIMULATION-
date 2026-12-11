import java.util.*;

public class Floor {
    private final int number;
    private final List<Table> tables = new ArrayList<>();
    private final List<Store> stores = new ArrayList<>();
    public Floor(int number, int... capacities) {
        this.number = number;
        for (int i = 0; i < capacities.length; i++) tables.add(new Table(i + 1, number, capacities[i]));
    }
    public int getNumber() { return number; }
    public List<Table> getTables() { return tables; }
    public List<Store> getStores() { return stores; }
    public int totalSeats() { return tables.stream().mapToInt(Table::getCapacity).sum(); }
    public int occupiedSeats() { return tables.stream().mapToInt(Table::getOccupied).sum(); }
    public String label() { return number + (number == 1 ? "st" : number == 2 ? "nd" : "rd") + " Floor"; }
}
