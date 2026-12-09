package solotrack;

import java.util.ArrayList;

/** Coordinates the course list, duplicate checking, and combined study total. */
public class GradeTracker {
    private final ArrayList<Course> courses = new ArrayList<>();

    public ArrayList<Course> getCourses() { return new ArrayList<>(courses); }

    public Course addCourse(String name) {
        Course course = new Course(name);
        for (Course existing : courses) {
            if (existing.getCourseName().equalsIgnoreCase(course.getCourseName())) {
                throw new IllegalArgumentException("That course already exists. Select it in the course list.");
            }
        }
        courses.add(course);
        return course;
    }

    public void removeCourse(Course course) {
        if (!courses.remove(course)) throw new IllegalArgumentException("Select a course first.");
    }

    public long getTotalStudyMinutes() {
        return sumStudyMinutes(0);
    }

    /** Recursion: the current course's minutes plus the rest of the course list. */
    private long sumStudyMinutes(int index) {
        if (index == courses.size()) return 0L;
        return courses.get(index).getStudyMinutes() + sumStudyMinutes(index + 1);
    }
}
