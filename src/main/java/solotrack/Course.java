package solotrack;

import java.util.ArrayList;

/** Owns one course's assignments and accumulated study time. */
public class Course {
    private final String courseName;
    private final ArrayList<Assignment> assignments = new ArrayList<>();
    private int studyMinutes;

    public Course(String courseName) {
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter a course name.");
        }
        this.courseName = courseName.trim();
    }

    public String getCourseName() { return courseName; }
    public ArrayList<Assignment> getAssignments() { return new ArrayList<>(assignments); }
    public int getStudyMinutes() { return studyMinutes; }

    public void addAssignment(Assignment assignment) {
        if (assignment == null) throw new IllegalArgumentException("Select an assignment.");
        assignments.add(assignment);
    }

    public void removeAssignment(Assignment assignment) {
        if (!assignments.remove(assignment)) {
            throw new IllegalArgumentException("Select an assignment in this course.");
        }
    }

    /** Equal weight per assignment, as specified in the progress report. */
    public double calculateAverage() {
        if (assignments.isEmpty()) return 0.0;
        double sum = 0.0;
        for (Assignment assignment : assignments) sum += assignment.getPercentage();
        return sum / assignments.size();
    }

    public void addStudyMinutes(int minutes) {
        if (minutes <= 0) throw new IllegalArgumentException("Study minutes must be a positive whole number.");
        if (studyMinutes > Integer.MAX_VALUE - minutes) {
            throw new IllegalArgumentException("The study-time total is too large.");
        }
        studyMinutes += minutes;
    }

    @Override
    public String toString() { return courseName; }
}
