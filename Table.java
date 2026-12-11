public class Table {
    private final int id, floor, capacity;
    private int occupied;
    public Table(int id, int floor, int capacity) { this.id = id; this.floor = floor; this.capacity = capacity; }
    public int getId() { return id; }
    public int getFloor() { return floor; }
    public int getCapacity() { return capacity; }
    public int getOccupied() { return occupied; }
    public int available() { return capacity - occupied; }
    /** Never lets occupancy exceed capacity. */
    public boolean occupy(int n) { if (n <= 0 || n > available()) return false; occupied += n; return true; }
    public void release(int n) { occupied = Math.max(0, occupied - n); }
    public String status() { return occupied == 0 ? "VACANT" : occupied == capacity ? "FULL" : occupied + "/" + capacity + " Occupied"; }
}
