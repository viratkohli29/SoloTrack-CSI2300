package solotrack;

/** A Quiz uses the shared Assignment score calculation. */
public class Quiz extends Assignment {
    public Quiz(String title, double points, double possiblePoints) {
        super(title, points, possiblePoints);
    }

    @Override
    public String getType() { return "Quiz"; }
}
