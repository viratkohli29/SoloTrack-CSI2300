package solotrack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Checks the model and saved-file behavior independently of JavaFX. */
class TrackerTest {
    @TempDir Path folder;

    @Test void calculatesPercentagesAndEqualWeightAverage() {
        Course c = new Course("CSI 2300");
        c.addAssignment(new Quiz("Quiz 1", 18, 20));
        c.addAssignment(new Exam("Exam 1", 40, 50));
        assertEquals(85.0, c.calculateAverage(), 0.000001);
        assertEquals(90.0, c.getAssignments().get(0).getPercentage(), 0.000001);
    }
    @Test void handlesEmptyAndZeroScores() {
        Course c = new Course("Empty");
        assertEquals(0.0, c.calculateAverage());
        c.addAssignment(new Homework("Missing", 0, 10));
        assertEquals(0.0, c.calculateAverage());
    }
    @Test void dispatchesSubclassTypesThroughBaseReferences() {
        Assignment[] assignments = {new Exam("E", 1, 2), new Quiz("Q", 1, 2), new Homework("H", 1, 2)};
        assertEquals("Exam", assignments[0].getType());
        assertEquals("Quiz", assignments[1].getType());
        assertEquals("Homework", assignments[2].getType());
        for (Assignment a : assignments) assertEquals(50.0, a.getPercentage());
    }
    @Test void rejectsInvalidNamesAndScores() {
        assertThrows(IllegalArgumentException.class, () -> new Course(" "));
        assertThrows(IllegalArgumentException.class, () -> new Assignment(null, 1, 2));
        assertThrows(IllegalArgumentException.class, () -> new Assignment(" ", 1, 2));
        assertThrows(IllegalArgumentException.class, () -> new Assignment("X", -1, 2));
        assertThrows(IllegalArgumentException.class, () -> new Assignment("X", 3, 2));
        assertThrows(IllegalArgumentException.class, () -> new Assignment("X", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Assignment("X", Double.NaN, 10));
        assertThrows(IllegalArgumentException.class, () -> new Assignment("X", 1, Double.POSITIVE_INFINITY));
    }
    @Test void normalizesNamesAndRejectsDuplicateCourses() {
        GradeTracker t = new GradeTracker();
        assertEquals("CSI 2300", t.addCourse(" CSI 2300 ").getCourseName());
        assertThrows(IllegalArgumentException.class, () -> t.addCourse("csi 2300"));
    }
    @Test void keepsCoursesAndAssignmentListsSeparateAndProtected() {
        GradeTracker t = new GradeTracker();
        Course c = t.addCourse("One"); Course d = t.addCourse("Two");
        c.addAssignment(new Homework("One", 1, 2));
        t.getCourses().clear(); c.getAssignments().clear();
        assertEquals(2, t.getCourses().size()); assertEquals(1, c.getAssignments().size());
        assertTrue(d.getAssignments().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> c.addAssignment(null));
    }
    @Test void removesAssignmentAndRecalculates() {
        Course c = new Course("One"); Assignment a = new Exam("Exam", 10, 10);
        c.addAssignment(a); c.addAssignment(new Quiz("Quiz", 0, 10));
        c.removeAssignment(a); assertEquals(0.0, c.calculateAverage());
        assertThrows(IllegalArgumentException.class, () -> c.removeAssignment(a));
    }
    @Test void totalsStudyTimeRecursivelyAndRemovesCourses() {
        GradeTracker t = new GradeTracker(); assertEquals(0, t.getTotalStudyMinutes());
        Course a = t.addCourse("One"); Course b = t.addCourse("Two");
        a.addStudyMinutes(30); a.addStudyMinutes(15); b.addStudyMinutes(60);
        assertEquals(45, a.getStudyMinutes()); assertEquals(105L, t.getTotalStudyMinutes());
        t.removeCourse(a); assertEquals(60L, t.getTotalStudyMinutes());
        assertThrows(IllegalArgumentException.class, () -> t.removeCourse(a));
    }
    @Test void rejectsInvalidStudyTimeAndOverflow() {
        Course c = new Course("One");
        assertThrows(IllegalArgumentException.class, () -> c.addStudyMinutes(0));
        assertThrows(IllegalArgumentException.class, () -> c.addStudyMinutes(-2));
        c.addStudyMinutes(Integer.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, () -> c.addStudyMinutes(1));
        assertEquals(Integer.MAX_VALUE, c.getStudyMinutes());
    }
    @Test void roundTripsTypesScoresUnicodeAndStudyTime() throws IOException {
        GradeTracker t = new GradeTracker(); Course c = t.addCourse("CSI\t2300 - परीक्षा");
        c.addAssignment(new Exam("Exam\n1", 18, 20));
        c.addAssignment(new Quiz("Quiz", 40, 50));
        c.addAssignment(new Homework("Homework", 5.5, 10)); c.addStudyMinutes(90);
        t.addCourse("Second");
        Path f = folder.resolve("roundtrip.solotrack"); TrackerStorage.save(t, f);
        GradeTracker loaded = TrackerStorage.load(f); Course result = loaded.getCourses().get(0);
        assertEquals(c.getCourseName(), result.getCourseName());
        assertEquals(2, loaded.getCourses().size()); assertEquals(90, result.getStudyMinutes());
        assertInstanceOf(Exam.class, result.getAssignments().get(0));
        assertInstanceOf(Quiz.class, result.getAssignments().get(1));
        assertInstanceOf(Homework.class, result.getAssignments().get(2));
        assertEquals("Exam\n1", result.getAssignments().get(0).getTitle());
        assertEquals(c.calculateAverage(), result.calculateAverage(), 0.000001);
    }
    @Test void savesEmptyTrackerAndReplacesExistingFile() throws IOException {
        Path f = folder.resolve("saved.solotrack"); GradeTracker t = new GradeTracker();
        TrackerStorage.save(t, f); assertTrue(TrackerStorage.load(f).getCourses().isEmpty());
        t.addCourse("New"); TrackerStorage.save(t, f);
        assertEquals("New", TrackerStorage.load(f).getCourses().get(0).getCourseName());
        try (var entries = Files.list(folder)) { assertEquals(1, entries.count()); }
    }
    @Test void rejectsMalformedAndUnsupportedFiles() throws IOException {
        String[] bad = {"", "OTHER\t1\n", "SOLOTRACK\t9\n", "SOLOTRACK\t1\nC\tbad\t-2\n",
                "SOLOTRACK\t1\nA\t0\tExam\tWA==\t1\t2\n", "SOLOTRACK\t1\nwhat\n",
                "SOLOTRACK\t1\nC\tT25l\t0\nA\t0\tExam\tWA==\tNaN\t10\n"};
        for (String text : bad) {
            Path file = folder.resolve("bad.solotrack"); Files.writeString(file, text);
            assertThrows(IOException.class, () -> TrackerStorage.load(file));
        }
    }
}
