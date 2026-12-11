import java.io.PrintStream;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Console UI following the target outputs in Appendix A.
 *  Run:  java Main            (real device clock)
 *        java Main --time=2026-12-12T10:00 --speed=1   (developer-only override for testing store days/hours) */
public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static CanteenSimulation sim;
    private static Customer me;
    private static final String EQ = "=".repeat(60), HASH = "#".repeat(60), DASH = "-".repeat(60);

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        LocalDateTime override = null; double speed = 1.0;
        for (String a : args) {
            if (a.startsWith("--time=")) override = LocalDateTime.parse(a.substring(7));
            if (a.startsWith("--speed=")) speed = Double.parseDouble(a.substring(8));
        }
        sim = new CanteenSimulation(new SimulationClock(override, speed));
        boot();
        me = register();
        sim.registerPlayer(me);
        me.setEntered(sim.now());
        mainMenu();
    }

    // ---------- helpers ----------
    private static String peso(double v) { return String.format("₱%,.2f", v); }
    private static void out(String s) { System.out.println(s); }
    private static String line() { if (!in.hasNextLine()) { out("\nInput closed. Goodbye."); System.exit(0); } return in.nextLine().trim(); }
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try { int v = Integer.parseInt(line()); if (v >= min && v <= max) return v; } catch (NumberFormatException e) { /* fall through */ }
            out("Invalid input. Enter a number from " + min + " to " + max + ".");
        }
    }
    private static double readMoney(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { double v = Double.parseDouble(line()); if (v >= 0) return v; out("Rejected: amount cannot be negative."); }
            catch (NumberFormatException e) { out("Invalid input. Enter an amount."); }
        }
    }
    private static boolean yesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (Y/N): ");
            String s = line().toUpperCase();
            if (s.equals("Y") || s.equals("YES")) return true;
            if (s.equals("N") || s.equals("NO")) return false;
            out("Please answer Y or N.");
        }
    }
    /** Every screen refreshes the canteen from the device clock first, then shows date/time. */
    private static void header(String title) {
        sim.tick();
        out("\n" + HASH + "\n" + title + "\n" + HASH);
        out("Current Date: " + sim.getClock().dateText());
        out("Current Time: " + sim.getClock().timeText() + (sim.getClock().isOverridden() ? "  [DEV TIME OVERRIDE]" : ""));
        if (me != null) out("Current Location: " + me.getLocation());
        out(EQ);
    }
    private static String status(Store s) { return s.isOpen(sim.now()) ? "OPEN" : "CLOSED"; }

    // ---------- boot and registration ----------
    private static void boot() {
        out(EQ + "\nATENEO DE NAGA UNIVERSITY\nSCHOOL CANTEEN\nSIMULATION SYSTEM\n" + EQ);
        out("Current Date: " + sim.getClock().dateText() + "\nCurrent Time: " + sim.getClock().timeText());
        out("System Status: INITIALIZING...");
        for (String s : new String[]{"Store Information", "Operating Schedules", "Food Menus", "Payment Methods", "Queue Information", "Canteen Environment"})
            out("Loading " + s + "...");
        out("System Ready!\n" + EQ);
    }
    private static Customer register() {
        out("WELCOME CUSTOMER\n" + EQ + "\nCurrent Location: Canteen Entrance");
        String name;
        do { System.out.print("Customer Name: "); name = line(); } while (name.isEmpty());
        out("Customer Type:\n[1] Student\n[2] Faculty\n[3] Staff\n[4] Visitor");
        int t = readInt("Select Customer Type: ", 1, 4);
        Customer c = switch (t) { case 1 -> new Student(name); case 2 -> new Faculty(name);
                                  case 3 -> new OtherCustomer(name, "Staff"); default -> new OtherCustomer(name, "Visitor"); };
        boolean pwd = yesNo("PWD?");
        c.setPwd(pwd, pwd && yesNo("PWD ID presented?"));
        boolean sen = yesNo("Senior Citizen?");
        c.setSenior(sen, sen && yesNo("Senior Citizen ID presented?"));
        c.setBalance("Cash", readMoney("Initial Cash balance: ₱"));
        c.setBalance("GCash", readMoney("Initial GCash balance: ₱"));
        c.setBalance("Maya", readMoney("Initial Maya balance: ₱"));
        return c;
    }

    // ---------- main menu ----------
    private static void mainMenu() {
        while (true) {
            header("MAIN MENU");
            out("[1] Explore Canteen\n[2] View My Orders\n[3] View My Balances\n[4] View Transaction History\n[5] View Canteen Status\n[6] Exit Canteen\n" + EQ);
            switch (readInt("Enter Choice: ", 1, 6)) {
                case 1 -> explore();
                case 2 -> myOrders();
                case 3 -> balances();
                case 4 -> history();
                case 5 -> canteenStatus();
                case 6 -> { if (exitCanteen()) return; }
            }
        }
    }

    // ---------- explore ----------
    private static void explore() {
        while (true) {
            header("EXPLORE CANTEEN");
            out("Welcome to Ateneo de Naga University School Canteen!\nAvailable Floors:");
            for (Floor f : sim.getFloors()) out("[" + f.getNumber() + "] " + f.label());
            out("[0] Return to Main Menu\n" + EQ);
            int f = readInt("Select Floor: ", 0, 3);
            if (f == 0) { me.moveTo(0, "Canteen Entrance"); return; }
            me.moveTo(f, sim.floor(f).label());
            floorMenu(sim.floor(f));
        }
    }
    private static void floorMenu(Floor fl) {
        while (true) {
            header(fl.label().toUpperCase());
            out("Available Stores:");
            List<Store> list = fl.getStores();
            for (int i = 0; i < list.size(); i++) out(String.format("[%d] %-30s %s", i + 1, list.get(i).getName(), status(list.get(i))));
            out("[0] Return to Floor Selection\n" + EQ);
            int c = readInt("Select Store: ", 0, list.size());
            if (c == 0) { me.moveTo(fl.getNumber(), fl.label()); return; }
            storeMenu(list.get(c - 1));
        }
    }
    private static void storeMenu(Store s) {
        me.moveTo(s.getFloor(), s.getName());
        while (true) {
            header("STORE INFORMATION");
            out("Store Name: " + s.getName() + "\nFloor: " + sim.floor(s.getFloor()).label() + "\nStore Status: " + status(s));
            out("Operating Days: " + s.getDaysLabel() + "\nOperating Hours: " + s.getHoursLabel());
            out("Ordering Method: " + (s.isWritten() ? "Written" : "Verbal"));
            out("Accepted Payment Methods:"); s.getPayments().forEach(p -> out("- " + p));
            out("Food Preparation: " + s.getPrepLabel() + "\nOrder Fulfillment: " + s.getFulfillment().label);
            out("Priority Policy: " + s.getPolicy().describe());
            out("Discount: " + (s.getDiscountRate() > 0 ? (int) (s.getDiscountRate() * 100) + "% for senior citizens and PWDs" : "None recorded"));
            out(EQ + "\n[1] View Food Menu\n[2] View Queue Status\n[3] Place an Order\n[4] View Seating Area\n[0] Return to Store List\n" + EQ);
            switch (readInt("Enter Choice: ", 0, 4)) {
                case 1 -> showMenu(s);
                case 2 -> queueStatus(s);
                case 3 -> placeOrder(s);
                case 4 -> seating();
                case 0 -> { return; }
            }
        }
    }
    private static void showMenu(Store s) {
        header("FOOD MENU");
        out("Store: " + s.getName() + "\nStore Status: " + status(s) + "\nAvailable Food Items:");
        for (int i = 0; i < s.getMenu().size(); i++) out(String.format("[%d] %-25s %s", i + 1, s.getMenu().get(i).name(), peso(s.getMenu().get(i).price())));
        out("Press Enter to return."); line();
    }
    private static void queueStatus(Store s) {
        while (true) {
            header("QUEUE MONITORING");
            out("Store: " + s.getName() + "\nCustomers Waiting: " + s.getQueue().waiting());
            Order mine = null;
            for (Order o : me.getOrders()) if (o.getStore() == s && o.getEntry() != null) mine = o;
            if (mine != null) {
                int pos = s.getQueue().positionOf(mine.getEntry());
                out("Your Queue Position: " + (pos > 0 ? pos : "-") + " (internal tracking)");
                out("Queue Status: " + (mine.getEntry().isServed() ? "COMPLETED" : pos == 0 ? "BEING SERVED" : "WAITING"));
            }
            out("[1] Refresh Queue Status\n[0] Return to Store Information");
            if (readInt("Enter Choice: ", 0, 1) == 0) return;
        }
    }

    // ---------- ordering ----------
    private static void placeOrder(Store s) {
        if (!s.isOpen(sim.now())) { out("\nSorry, " + s.getName() + " is CLOSED. Ordering is restricted. Returning to store selection."); return; }
        Order order = new Order(sim.nextOrderRef(), s, sim.now());
        while (true) {
            order.clearItems();
            do {
                header("PLACE AN ORDER");
                out("Store: " + s.getName() + "\nOrdering Method: " + (s.isWritten() ? "Written" : "Verbal") + "\nAvailable Food Items:");
                for (int i = 0; i < s.getMenu().size(); i++) out(String.format("[%d] %-25s %s", i + 1, s.getMenu().get(i).name(), peso(s.getMenu().get(i).price())));
                out("[0] Cancel Order");
                int pick = readInt("Select Item: ", 0, s.getMenu().size());
                if (pick == 0) { out("Order cancelled."); return; }
                int qty = readInt("Quantity: ", 1, 50);
                order.addItem(s.getMenu().get(pick - 1), qty);
                out("Item Added Successfully!");
            } while (yesNo("Add another item?"));

            order.computeTotals(me);
            header("ORDER SUMMARY");
            out("Store: " + s.getName() + "\nSelected Items:");
            order.getItems().forEach(oi -> out(String.format("%-30s x %-3d %s", oi.item().name(), oi.qty(), peso(oi.subtotal()))));
            out(DASH + "\nSubtotal: " + peso(order.getSubtotal()));
            out("Customer Classification:\nPWD: " + (me.isPwd() ? "YES" : "NO") + "\nSenior Citizen: " + (me.isSenior() ? "YES" : "NO"));
            out("Applicable Discount: " + (order.getDiscount() > 0 ? (int) (s.getDiscountRate() * 100) + "%" : "None") + "\nDiscount Amount: " + peso(order.getDiscount()));
            out(DASH + "\nTOTAL AMOUNT: " + peso(order.getTotal()) + "\n" + EQ + "\n[1] Confirm Order\n[2] Modify Order\n[3] Cancel Order\n" + EQ);
            int c = readInt("Enter Choice: ", 1, 3);
            if (c == 3) { out("Order cancelled."); return; }
            if (c == 1) break;
        }
        if (!s.isOpen(sim.now())) { out("\n" + s.getName() + " has just closed and admits no new customers. Order cancelled."); return; }

        // queue assignment (after items are confirmed, before payment)
        boolean priority = s.getPolicy().isPriority(me);
        StoreQueue.QueueEntry entry = s.enqueue(me.getName(), priority, sim.now(), order);
        order.setEntry(entry);
        header("QUEUE ASSIGNMENT");
        out("Store: " + s.getName() + "\nCustomer Type: " + me.getType() + "\nPWD: " + (me.isPwd() ? "YES" : "NO") + "   Senior Citizen: " + (me.isSenior() ? "YES" : "NO"));
        out("Store Priority Policy: " + s.getPolicy().describe() + "\nID Verification: " + s.getPolicy().idCheck(me));
        out("Assigned Queue: " + (priority ? "PRIORITY QUEUE" : "REGULAR QUEUE") + "\nQueue Position: " + s.getQueue().positionOf(entry) + " (Internal Tracking)");
        out(EQ + "\n[1] Proceed to Payment\n[2] Cancel Order");
        if (readInt("Enter Choice: ", 1, 2) == 2) { s.getQueue().remove(entry); out("Order cancelled."); return; }

        if (!pay(order)) { s.getQueue().remove(entry); out("Payment cancelled. Order removed from the queue."); return; }
        me.getOrders().add(order);
        orderStatus(order);
    }
    private static boolean pay(Order order) {
        Store s = order.getStore();
        while (true) {
            header("PAYMENT");
            out("Store: " + s.getName() + "\nOrder Reference: " + order.getRef() + "\nOrder Total: " + peso(order.getTotal()) + "\nAccepted Payment Methods:");
            List<PaymentMethod> ms = s.getPayments();
            for (int i = 0; i < ms.size(); i++) out("[" + (i + 1) + "] " + ms.get(i));
            out("[0] Cancel Payment\nAvailable Balances:\nCash: " + peso(me.getBalance("Cash")) + "\nGCash: " + peso(me.getBalance("GCash")) + "\nMaya: " + peso(me.getBalance("Maya")));
            int c = readInt("Select Payment Method: ", 0, ms.size());
            if (c == 0) return false;
            PaymentMethod m = ms.get(c - 1);
            double tendered = order.getTotal();
            if (m instanceof Cash) tendered = readMoney("Amount Tendered: ₱");
            if (!s.accepts(m)) { out("Payment method not accepted."); continue; }
            out("[1] Confirm Payment\n[2] Cancel Payment");
            if (readInt("Enter Choice: ", 1, 2) == 2) return false;      // nothing deducted
            PaymentMethod.Result r = m.pay(me, order.getTotal(), tendered);
            me.getTransactions().add(new Transaction(sim.nextTrxRef(), order, order.getTotal(), m.getName(), r.ok(), sim.now()));
            if (!r.ok()) { out("\nPAYMENT FAILED: " + r.message() + " Balance unchanged. Try another payment attempt."); continue; }
            order.markPaid(m);
            out("\n" + EQ + "\nPAYMENT CONFIRMATION\n" + EQ + "\nPayment Status: SUCCESSFUL\nPayment Method: " + m.getName().toUpperCase());
            out("Order Total: " + peso(order.getTotal()));
            if (m instanceof Cash) out("Amount Tendered: " + peso(tendered) + "\nChange: " + peso(r.change()));
            out("Remaining " + m.getName() + " Balance: " + peso(me.getBalance(m.getName())) + "\nTransaction Recorded Successfully!");
            return true;
        }
    }

    // ---------- order status, claiming ----------
    private static void orderStatus(Order o) {
        while (true) {
            header("ORDER STATUS");
            o.refresh(sim.now());
            out("Order Reference: " + o.getRef() + "\nStore: " + o.getStore().getName() + "\nPayment Status: " + (o.isPaid() ? "PAID" : "UNPAID") + "\nOrder Progress:");
            for (OrderStatus st : OrderStatus.values())
                out((st.ordinal() <= o.getStatus().ordinal() ? "[COMPLETED] " : "[PENDING] ") + st.label);
            out(DASH + "\nCurrent Order Status: " + o.getStatus().label.toUpperCase());
            out("Fulfillment Method: " + o.getStore().getFulfillment().label + "\nClaim Location: " + o.getStore().getName() + " " + o.getStore().getFulfillment().claimAt);
            out(EQ + "\n[1] Refresh Order Status\n" + (o.getStatus() == OrderStatus.READY ? "[2] Claim Order\n" : "") + "[0] Back");
            int c = readInt("Enter Choice: ", 0, o.getStatus() == OrderStatus.READY ? 2 : 1);
            if (c == 0) return;
            if (c == 2) claim(o);
        }
    }
    private static void claim(Order o) {
        header("CLAIM ORDER");
        out("Order Reference: " + o.getRef() + "\nCurrent Status: READY FOR CLAIMING");
        if (yesNo("Have you claimed your order?")) {
            o.claim(); out("Order Status: CLAIMED");
            if (yesNo("Has the order been completely fulfilled?")) { o.complete(); out("Order Status: COMPLETED\nOrder Successfully Fulfilled!"); }
            else out("Order remains CLAIMED until fulfillment is completed.");
        }
    }
    private static void myOrders() {
        while (true) {
            header("MY ORDERS");
            List<Order> os = me.getOrders();
            if (os.isEmpty()) { out("You have no orders yet.\nPress Enter to return."); line(); return; }
            for (int i = 0; i < os.size(); i++) { Order o = os.get(i); o.refresh(sim.now());
                out(String.format("[%d] %s | %s | Items: %d | %s | %s", i + 1, o.getRef(), o.getStore().getName(), o.itemCount(), peso(o.getTotal()), o.getStatus().label)); }
            out("[0] Return to Main Menu");
            int c = readInt("Select order to view: ", 0, os.size());
            if (c == 0) return;
            Order o = os.get(c - 1);
            header("ORDER DETAILS");
            out("Order Reference: " + o.getRef() + "\nStore: " + o.getStore().getName() + "\nFloor: " + sim.floor(o.getStore().getFloor()).label() + "\nOrder Items:");
            o.getItems().forEach(oi -> out(String.format("%-25s x %-3d %s", oi.item().name(), oi.qty(), peso(oi.subtotal()))));
            out("Subtotal: " + peso(o.getSubtotal()) + "\nDiscount: " + peso(o.getDiscount()) + "\nTotal Amount: " + peso(o.getTotal()));
            out("Payment Method: " + (o.getMethod() == null ? "-" : o.getMethod().getName().toUpperCase()) + "\nOrder Status: " + o.getStatus().label.toUpperCase());
            out("Order Date/Time: " + o.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM d, yyyy hh:mm a")) + "\nPress Enter to open order status."); line();
            orderStatus(o);
        }
    }
    private static void balances() {
        header("MY BALANCES");
        out("Available Balances:\nCash: " + peso(me.getBalance("Cash")) + "\nGCash: " + peso(me.getBalance("GCash")) + "\nMaya: " + peso(me.getBalance("Maya")));
        out(DASH + "\nTOTAL AVAILABLE BALANCE: " + peso(me.totalBalance()) + "\nPress Enter to return."); line();
    }
    private static void history() {
        header("TRANSACTION HISTORY");
        if (me.getTransactions().isEmpty()) out("No transactions yet.");
        for (Transaction t : me.getTransactions())
            out("Transaction " + t.ref() + ": Food Purchase | Order " + t.order().getRef() + " | " + t.order().getStore().getName() + " | " + peso(t.amount())
                + " | " + t.method() + " | " + (t.success() ? "SUCCESSFUL" : "FAILED") + " | " + t.time().format(DateTimeFormatter.ofPattern("MMM d hh:mm a")));
        out("Press Enter to return."); line();
    }

    // ---------- seating ----------
    private static void seating() {
        if (me.getTable() != null) {
            header("SEATING");
            out("You are seated at Table " + me.getTable().getId() + " (" + sim.floor(me.getTable().getFloor()).label() + "), party of " + me.getTableParty() + ".\n[1] Leave Table\n[0] Back");
            if (readInt("Enter Choice: ", 0, 1) == 1) { me.leaveTable(); out("Table Successfully Released!"); }
            return;
        }
        header("SEATING AREA");
        for (Floor f : sim.getFloors()) out("[" + f.getNumber() + "] " + f.label());
        out("[0] Return to Previous Menu");
        int fn = readInt("Select Floor: ", 0, 3);
        if (fn == 0) return;
        Floor fl = sim.floor(fn);
        out("\nTABLE STATUS - " + fl.label());
        for (Table t : fl.getTables()) out("Table " + t.getId() + ": " + t.status() + " (capacity " + t.getCapacity() + ")");
        out("Total Available Seats: " + (fl.totalSeats() - fl.occupiedSeats()));
        int party = readInt("Number of Customers in Party: ", 1, 20);
        List<Table> ok = new ArrayList<>();
        for (Table t : fl.getTables()) if (t.available() >= party) ok.add(t);
        if (ok.isEmpty()) { out("No table on this floor can seat a party of " + party + "."); return; }
        out("Available Tables:");
        for (int i = 0; i < ok.size(); i++) out("[" + (i + 1) + "] Table " + ok.get(i).getId() + " (" + ok.get(i).available() + " seats free)");
        out("[0] Cancel Seating");
        int c = readInt("Select Table: ", 0, ok.size());
        if (c == 0) return;
        Table t = ok.get(c - 1);
        if (t.occupy(party)) { me.sit(t, party); me.moveTo(fl.getNumber(), "Table " + t.getId() + ", " + fl.label()); out("Table Successfully Assigned!\nAssigned Table: Table " + t.getId() + "\nParty Size: " + party); }
        else out("Selection prevented: not enough seats.");
    }

    // ---------- canteen status and performance measures ----------
    private static void canteenStatus() {
        while (true) {
            header("CANTEEN STATUS");
            long open = sim.getStores().stream().filter(s -> s.isOpen(sim.now())).count();
            out("STORE AVAILABILITY\nTotal Stores: " + sim.getStores().size() + "\nOpen Stores: " + open + "\nClosed Stores: " + (sim.getStores().size() - open));
            out("\nCUSTOMER ACTIVITY\nCustomers Arrived: " + sim.getArrived() + "\nCustomers Departed: " + sim.getDeparted() + "\nCustomers Currently Inside: " + sim.getInside());
            out("Foodpanda Orders (Kuya's Platter): " + sim.getDeliveryOrders());
            out(String.format("\nSEATING OCCUPANCY\nTotal Seats: %d\nOccupied Seats: %d\nAvailable Seats: %d\nOccupancy Rate: %.2f%%",
                sim.totalSeats(), sim.totalOccupied(), sim.totalSeats() - sim.totalOccupied(), sim.occupancyRate()));
            out("\nQUEUE MONITORING");
            for (Store s : sim.getStores()) out(String.format("%-30s %-7s %d waiting", s.getName() + ":", status(s), s.getQueue().waiting()));
            out(EQ + "\n[1] View Store Status\n[2] View Floor Occupancy\n[3] View Performance Measures\n[0] Return to Main Menu\n" + EQ);
            switch (readInt("Enter Choice: ", 0, 3)) {
                case 1 -> { header("STORE STATUS"); for (Store s : sim.getStores())
                        out(s.getName() + " | " + status(s) + " | " + s.getHoursLabel() + " | Queue: " + s.getQueue().waiting() + " waiting");
                    out("Press Enter to return."); line(); }
                case 2 -> { header("FLOOR OCCUPANCY"); for (Floor f : sim.getFloors())
                        out(f.label() + ": Occupied " + f.occupiedSeats() + " | Available " + (f.totalSeats() - f.occupiedSeats()));
                    out("Press Enter to return."); line(); }
                case 3 -> performance();
                case 0 -> { return; }
            }
        }
    }
    private static void performance() {
        header("PERFORMANCE MEASURES");
        out(String.format("%-30s %10s %10s %8s", "Store", "Avg wait", "Max wait", "Served"));
        for (Store s : sim.getStores()) out(String.format("%-30s %7.1f min %6.1f min %8d", s.getName(), s.avgWaitMinutes(), s.maxWaitMinutes(), s.getServed()));
        int ph = sim.peakHour();
        out(String.format("\nTable utilization (average): %.1f%%\nPeak hour: %s", sim.averageUtilization(), ph < 0 ? "n/a" : String.format("%02d:00", ph)));
        out("Customers who left (queue too long): " + sim.getLeftLongQueue() + "\nCustomers who left (no table free): " + sim.getLeftNoTable());
        out("Press Enter to return."); line();
    }

    // ---------- exit ----------
    private static boolean exitCanteen() {
        header("EXIT CANTEEN");
        List<Order> unclaimed = new ArrayList<>();
        for (Order o : me.getOrders()) { o.refresh(sim.now()); if (o.isUnclaimed()) unclaimed.add(o); }
        if (!unclaimed.isEmpty()) {
            out("WARNING: you have " + unclaimed.size() + " unclaimed order(s):");
            unclaimed.forEach(o -> out("- " + o.getRef() + " (" + o.getStore().getName() + ") " + o.getStatus().label));
            if (!yesNo("Exit anyway? Unclaimed orders stay unclaimed in the record")) return false;
        } else if (!yesNo("Are you sure you want to exit?")) return false;
        boolean hadTable = me.getTable() != null;
        int tableId = hadTable ? me.getTable().getId() : 0;
        me.leaveTable();
        sim.playerLeft();
        LocalDateTime now = sim.now();
        header("CUSTOMER SUMMARY");
        out("Customer Name: " + me.getName() + "\nTime Entered: " + me.getEntered().format(DateTimeFormatter.ofPattern("hh:mm a")) + "\nTime Exited: " + now.format(DateTimeFormatter.ofPattern("hh:mm a")));
        out("Total Time Inside: " + Duration.between(me.getEntered(), now).toMinutes() + " minute(s)\n" + DASH);
        double spent = me.getOrders().stream().filter(Order::isPaid).mapToDouble(Order::getTotal).sum();
        out("ORDER SUMMARY\nTotal Orders: " + me.getOrders().size() + "\nTotal Items Purchased: " + me.getOrders().stream().mapToInt(Order::itemCount).sum() + "\nTotal Amount Spent: " + peso(spent));
        out(DASH + "\nFINAL BALANCES\nCash: " + peso(me.getBalance("Cash")) + "\nGCash: " + peso(me.getBalance("GCash")) + "\nMaya: " + peso(me.getBalance("Maya")));
        out(DASH + "\nSEATING SUMMARY\nTable Assigned: " + (hadTable ? "Table " + tableId : "None") + "\nTable Released: " + (hadTable ? "YES" : "N/A"));
        out(DASH + "\nVISIT SUMMARY\nStores Visited: " + me.getOrders().stream().map(Order::getStore).distinct().count()
            + "\nTransactions Completed: " + me.getTransactions().stream().filter(Transaction::success).count()
            + "\nOrders Completed: " + me.getOrders().stream().filter(o -> o.getStatus() == OrderStatus.COMPLETED).count());
        out(EQ + "\nTHANK YOU FOR VISITING THE\nATENEO DE NAGA UNIVERSITY\nSCHOOL CANTEEN!\nHAVE A NICE DAY!\n" + EQ + "\nSYSTEM TERMINATED\n" + EQ);
        return true;
    }
}
