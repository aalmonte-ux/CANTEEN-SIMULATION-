import java.util.Random;

public interface PreparationMethod {
    int minutes(Random r);
    String label();
}
class CookedOnOrder implements PreparationMethod {
    public int minutes(Random r) { return 5 + r.nextInt(6); }       // 5-10 min (assumption)
    public String label() { return "Cooked upon ordering"; }
}
class ReadyToServe implements PreparationMethod {
    public int minutes(Random r) { return 1; }                      // about 1 min (assumption)
    public String label() { return "Ready to serve"; }
}
class ReheatedAssembled implements PreparationMethod {
    public int minutes(Random r) { return 2 + r.nextInt(3); }       // 2-4 min (assumption)
    public String label() { return "Reheated / assembled upon ordering"; }
}
