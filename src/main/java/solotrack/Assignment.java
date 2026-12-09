package solotrack;

import java.util.Locale;

/** Shared score data and validation for all assignment types. */
public class Assignment {
    private final String title;
    private final double points;
    private final double possiblePoints;

    public Assignment(String title, double points, double possiblePoints) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter an assignment title.");
        }
        if (!Double.isFinite(possiblePoints) || possiblePoints <= 0) {
            throw new IllegalArgumentException("Possible points must be a finite number greater than zero.");
        }
        if (!Double.isFinite(points) || points < 0 || points > possiblePoints) {
            throw new IllegalArgumentException("Earned points must be between zero and possible points.");
        }
        this.title = title.trim();
        this.points = points;
        this.possiblePoints = possiblePoints;
    }

    public String getTitle() { return title; }
    public double getPoints() { return points; }
    public double getPossiblePoints() { return possiblePoints; }
    public double getPercentage() { return (points / possiblePoints) * 100.0; }

    /** Subclasses override this method; callers can still use an Assignment reference. */
    public String getType() { return "Assignment"; }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s (%s): %.2f%%", title, getType(), getPercentage());
    }
}
