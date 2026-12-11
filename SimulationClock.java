import java.time.*;
import java.time.format.DateTimeFormatter;

/** Reads the device's real date and time. A developer-only override (for testing store days/hours) can shift or speed up the clock. */
public class SimulationClock {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm:ss a");
    private final long startReal = System.currentTimeMillis();
    private final long startSim;
    private final double speed;
    private final boolean overridden;

    /** @param override start the clock at this date/time instead of the device time (null = real device clock) @param speed 1.0 = real time */
    public SimulationClock(LocalDateTime override, double speed) {
        this.speed = speed;
        this.overridden = override != null || speed != 1.0;
        this.startSim = override == null ? startReal
                : override.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public LocalDateTime now() {
        long sim = startSim + (long) ((System.currentTimeMillis() - startReal) * speed);
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(sim), ZoneId.systemDefault());
    }
    public String dateText() { return now().format(DATE); }
    public String timeText() { return now().format(TIME); }
    public boolean isOverridden() { return overridden; }
}
