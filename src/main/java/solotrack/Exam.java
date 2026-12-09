package solotrack;

/** A Exam uses the shared Assignment score calculation. */
public class Exam extends Assignment {
    public Exam(String title, double points, double possiblePoints) {
        super(title, points, possiblePoints);
    }

    @Override
    public String getType() { return "Exam"; }
}
