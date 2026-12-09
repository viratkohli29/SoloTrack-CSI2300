package solotrack;

/** A Homework uses the shared Assignment score calculation. */
public class Homework extends Assignment {
    public Homework(String title, double points, double possiblePoints) {
        super(title, points, possiblePoints);
    }

    @Override
    public String getType() { return "Homework"; }
}
