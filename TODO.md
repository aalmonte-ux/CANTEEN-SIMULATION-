# Canteen Simulation System: To-Do List

Legend: [x] done in the starter code, [~] partly done / needs your input, [ ] still to do

## A. Data you still need to confirm (from the proposal's "To be confirmed" items)
- [ ] Replace the placeholder menus ("Food Item 1-3") with each store's real items and prices (`CanteenSimulation.sampleMenu()`)
- [ ] Kuya Kim Cuisine: operating days (code assumes Mon-Sat)
- [ ] MRD Food Stall: operating hours (code assumes 7:00 AM - 5:00 PM) and whether it opens some Saturdays
- [ ] Cocina Grill and Restaurant: open or closed on Sundays (code assumes open)
- [ ] Flavorful Fiesta: exact ID rule ("depends on store policy"; code assumes PWD ID required) and whether handover is truly immediate
- [ ] Which floor each store is on (code assumes: 1st = Bam Bam's, JBI, Kuya's Platter; 2nd = Flavorful Fiesta, Kuya Kim; 3rd = Cocina, MRD, Puting Bahay)
- [ ] Real table layout per floor (code uses 6 tables x 3 floors = 72 seats; target output shows 70)
- [ ] Holidays: add dates to `Store.HOLIDAYS`

## B. Design (Section III)
- [x] Customer (abstract) -> Student, Faculty, OtherCustomer
- [x] PriorityPolicy (interface) -> PriorityLanePolicy, FirstComeFirstServed
- [x] PaymentMethod (abstract) -> Cash, GCash, Maya
- [x] PreparationMethod (interface) -> CookedOnOrder, ReadyToServe, ReheatedAssembled
- [x] Store, StoreQueue, Floor, Table, Order/OrderItem/MenuItem/Transaction, SimulationClock, CanteenSimulation
- [ ] Draw the final class diagram (UML) from the code for the paper

## C. Features (Section II.C and Appendix A screens)
- [x] Boot screen, registration (name, type, PWD/senior + ID, balances, negative balance rejected)
- [x] Floor exploration, store list with OPEN/CLOSED from the device clock
- [x] Store information, menu, queue status, seating from the store menu
- [x] Ordering (items, quantities, subtotal, 20% Kuya's Platter discount, confirm/modify/cancel)
- [x] Queue assignment per store policy and ID rule (priority vs regular, classification kept)
- [x] Payment (accepted methods, insufficient funds, change, cancel = no deduction, transaction history)
- [x] Order statuses: Received -> Payment Confirmed -> Preparing -> Ready for Claiming -> Claimed -> Completed
- [x] Claiming, My Orders, My Balances, Transaction History
- [x] Seating (capacity check, party size, leave table)
- [x] Background customers, departures, Foodpanda orders, lunch-peak arrivals, fixed random seed
- [x] Canteen status, floor occupancy, performance measures (Section IV.E)
- [x] Exit with unclaimed-order warning, customer summary
- [~] Edge rule "store closes with customers in line": queue is finished and no new customers admitted; test it at closing time
- [ ] Hide or remove the `--time` / `--speed` developer override before final submission/demo (or keep it documented as developer-only)

## D. Testing (Section IV.D). Use `java Main --time=YYYY-MM-DDTHH:mm` to test each row
- [ ] Negative balance -> rejected (try -50)
- [ ] Letter typed where a number is expected -> prompts again
- [ ] Kuya Kim Cuisine at 5:01 PM -> closed
- [ ] Kuya's Platter on a Friday 10:00 AM -> closed
- [ ] Saturday: Kuya's Platter and Puting Bahay closed, JBI open
- [ ] Bam Bam's at 7:20 PM open, at 7:35 PM closed
- [ ] PWD with / without ID at Kuya Kim Cuisine (priority vs regular)
- [ ] Faculty at Kuya Kim Cuisine and JBI Food Stop
- [ ] Senior without ID at JBI Food Stop -> priority
- [ ] PWD/senior at Kuya's Platter (Mon-Thu) -> priority + 20% discount
- [ ] Puting Bahay -> regular queue
- [ ] Maya at Kuya Kim Cuisine -> not offered/rejected
- [ ] Cash 200 vs order 260 -> insufficient, balance stays 200
- [ ] Cash 500 vs order 260 -> change 240
- [ ] Party of 5 on a 4-seat table, full table -> selection prevented
- [ ] Leave table -> seats freed
- [ ] Exit with unclaimed order -> warning

## E. Documentation and submission
- [ ] Update the proposal's Section V (results, limitations) with real test output screenshots
- [ ] Add Javadoc/comments per class (the code already has short ones)
- [ ] Final cleanup: consistent naming, remove unused code, run on a clean machine (Java 17+)

## How to run
```
javac -encoding UTF-8 *.java
java Main
java Main --time=2026-12-10T11:30     (test: Thursday lunch time)
java Main --time=2026-12-12T10:00 --speed=60   (Saturday, clock runs 60x faster)
```
If the peso sign (₱) looks garbled on Windows, run `chcp 65001` first.
