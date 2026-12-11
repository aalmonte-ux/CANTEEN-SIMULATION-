import java.time.*;
import java.util.*;

/** Coordinates floors, stores, background customers and the device clock. */
public class CanteenSimulation {
    private static final int LONG_QUEUE = 8;                       // background customers balk beyond this
    private final SimulationClock clock;
    private final Random rng = new Random(2026);                   // fixed seed (reproducible background traffic)
    private final List<Floor> floors = new ArrayList<>();
    private final List<Store> stores = new ArrayList<>();
    private final List<Guest> guests = new ArrayList<>();
    private LocalDateTime lastTick;
    private int arrived, departed, deliveryOrders, leftLongQueue, leftNoTable, orderCounter, trxCounter;
    private final long[] occSum = new long[24], occSamples = new long[24];

    private static class Guest { LocalDateTime leaveAt; Table table; int party; }

    public CanteenSimulation(SimulationClock clock) {
        this.clock = clock;
        buildFloors();
        buildStores();
        lastTick = clock.now().minusMinutes(60);                   // one-hour warm-up so queues/tables are not empty
        tick();
    }

    // ---------- configuration (from interviews; see TODO.md for items still "to be confirmed") ----------
    private void buildFloors() {
        floors.add(new Floor(1, 4, 6, 2, 4, 4, 4));
        floors.add(new Floor(2, 4, 6, 2, 4, 4, 4));
        floors.add(new Floor(3, 4, 6, 2, 4, 4, 4));
    }
    private MenuItem[] sampleMenu() {   // TODO: replace with real menu items and prices from the interviews
        return new MenuItem[]{ new MenuItem("Food Item 1", 85), new MenuItem("Food Item 2", 90), new MenuItem("Food Item 3", 50) };
    }
    private void buildStores() {
        add(new FlavorfulFiesta());
        add(new KuyaKimCuisine());
        add(new BamBams());
        add(new CocinaGrill());
        add(new JbiFoodStop());
        add(new KuyasPlatter());
        add(new MrdFoodStall());
        add(new PutingBahayEatery());
    }
    private void add(Store s) {
        s.menu(sampleMenu());
        stores.add(s);
        floors.get(s.getFloor() - 1).getStores().add(s);
    }

    // ---------- clock-driven updates ----------
    public LocalDateTime now() { return clock.now(); }
    public SimulationClock getClock() { return clock; }

    /** Brings the whole canteen up to the device time. Call before showing any screen. */
    public void tick() {
        LocalDateTime now = clock.now();
        long minutes = Math.min(Duration.between(lastTick, now).toMinutes(), 720);
        for (long m = 1; m <= minutes; m++) simulateMinute(lastTick.plusMinutes(m));
        if (minutes > 0) lastTick = lastTick.plusMinutes(minutes);
        for (Store s : stores) s.getQueue().advance(now);
        for (Customer c : playerList) for (Order o : c.getOrders()) o.refresh(now);
    }
    private final List<Customer> playerList = new ArrayList<>();
    public void registerPlayer(Customer c) { playerList.add(c); arrived++; }
    public void playerLeft() { departed++; }

    private void simulateMinute(LocalDateTime t) {
        // departures
        Iterator<Guest> it = guests.iterator();
        while (it.hasNext()) {
            Guest g = it.next();
            if (!t.isBefore(g.leaveAt)) { if (g.table != null) g.table.release(g.party); departed++; it.remove(); }
        }
        List<Store> open = openStores(t);
        if (!open.isEmpty()) {
            int h = t.getHour();
            double rate = (h >= 11 && h < 13) ? 0.9 : (h >= 7 && h < 17) ? 0.35 : 0.1;   // higher at lunch peak (assumption)
            if (rng.nextDouble() < rate) arrive(t, open);
            for (Store s : open) {                                                    // delivery orders, e.g. Foodpanda at Kuya's Platter
                if (s.deliveryRatePerMinute() > 0 && rng.nextDouble() < s.deliveryRatePerMinute()) {
                    deliveryOrders++;
                    s.enqueue(s.deliveryLabel(), false, t, null);
                }
            }
        }
        for (Store s : stores) s.getQueue().advance(t);
        int occ = totalOccupied();
        occSum[t.getHour()] += occ; occSamples[t.getHour()]++;
    }
    private void arrive(LocalDateTime t, List<Store> open) {
        arrived++;
        Store s = weightedPick(open);
        if (s.getQueue().waiting() >= LONG_QUEUE) { leftLongQueue++; departed++; return; }
        boolean pri = s.getPolicy().hasPriorityLane() && rng.nextDouble() < 0.10;
        s.enqueue("Background customer", pri, t, null);
        Guest g = new Guest();
        g.leaveAt = t.plusMinutes(20 + rng.nextInt(21));                                // 20-40 min stay (assumption)
        if (rng.nextDouble() < 0.6) {
            g.party = 1 + rng.nextInt(3);
            List<Table> fits = new ArrayList<>();
            for (Floor f : floors) for (Table tb : f.getTables()) if (tb.available() >= g.party) fits.add(tb);
            if (fits.isEmpty()) { leftNoTable++; departed++; return; }
            g.table = fits.get(rng.nextInt(fits.size()));
            g.table.occupy(g.party);
        }
        guests.add(g);
    }
    private Store weightedPick(List<Store> open) {
        double total = open.stream().mapToDouble(Store::getTrafficWeight).sum(), r = rng.nextDouble() * total;
        for (Store s : open) { r -= s.getTrafficWeight(); if (r <= 0) return s; }
        return open.get(open.size() - 1);
    }
    private List<Store> openStores(LocalDateTime t) {
        List<Store> l = new ArrayList<>();
        for (Store s : stores) if (s.isOpen(t)) l.add(s);
        return l;
    }

    // ---------- queries ----------
    public List<Floor> getFloors() { return floors; }
    public Floor floor(int n) { return floors.get(n - 1); }
    public List<Store> getStores() { return stores; }
    public Store byName(String n) { return stores.stream().filter(s -> s.getName().equals(n)).findFirst().orElseThrow(); }
    public String nextOrderRef() { return String.format("ORD-%03d", ++orderCounter); }
    public String nextTrxRef() { return String.format("TRX-%03d", ++trxCounter); }
    public int getArrived() { return arrived; }
    public int getDeparted() { return departed; }
    public int getInside() { return arrived - departed; }
    public int getDeliveryOrders() { return deliveryOrders; }
    public int getLeftLongQueue() { return leftLongQueue; }
    public int getLeftNoTable() { return leftNoTable; }
    public int totalSeats() { return floors.stream().mapToInt(Floor::totalSeats).sum(); }
    public int totalOccupied() { return floors.stream().mapToInt(Floor::occupiedSeats).sum(); }
    public double occupancyRate() { return 100.0 * totalOccupied() / totalSeats(); }
    public double averageUtilization() {
        long s = 0, n = 0;
        for (int h = 0; h < 24; h++) { s += occSum[h]; n += occSamples[h]; }
        return n == 0 ? 0 : 100.0 * s / n / totalSeats();
    }
    /** Hour of day with the highest average occupancy, or -1 if no data yet. */
    public int peakHour() {
        int best = -1; double bestAvg = -1;
        for (int h = 0; h < 24; h++) if (occSamples[h] > 0 && (double) occSum[h] / occSamples[h] > bestAvg) { bestAvg = (double) occSum[h] / occSamples[h]; best = h; }
        return best;
    }
}
