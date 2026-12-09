package solotrack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.List;

/** Reads and writes a versioned UTF-8 file, without Java object deserialization. */
public final class TrackerStorage {
    private static final String HEADER = "SOLOTRACK\t1";
    private TrackerStorage() { }

    public static void save(GradeTracker tracker, Path destination) throws IOException {
        StringBuilder text = new StringBuilder(HEADER).append('\n');
        List<Course> courses = tracker.getCourses();
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            text.append("C\t").append(encode(course.getCourseName())).append('\t')
                    .append(course.getStudyMinutes()).append('\n');
            for (Assignment assignment : course.getAssignments()) {
                text.append("A\t").append(i).append('\t').append(assignment.getType())
                        .append('\t').append(encode(assignment.getTitle())).append('\t')
                        .append(assignment.getPoints()).append('\t')
                        .append(assignment.getPossiblePoints()).append('\n');
            }
        }
        Path target = destination.toAbsolutePath();
        Path temporary = Files.createTempFile(target.getParent(), ".solotrack-", ".tmp");
        try {
            Files.writeString(temporary, text, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    /** Builds a separate tracker, so a failed load cannot erase the current data. */
    public static GradeTracker load(Path source) throws IOException {
        List<String> lines = Files.readAllLines(source, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) {
            throw new IOException("This is not a supported SoloTrack file.");
        }
        GradeTracker loaded = new GradeTracker();
        for (int lineNumber = 1; lineNumber < lines.size(); lineNumber++) {
            String[] parts = lines.get(lineNumber).split("\t", -1);
            try {
                if (parts.length == 3 && "C".equals(parts[0])) {
                    Course course = loaded.addCourse(decode(parts[1]));
                    int minutes = Integer.parseInt(parts[2]);
                    if (minutes < 0) throw new IllegalArgumentException("Negative study time.");
                    if (minutes > 0) course.addStudyMinutes(minutes);
                } else if (parts.length == 6 && "A".equals(parts[0])) {
                    int index = Integer.parseInt(parts[1]);
                    Course course = loaded.getCourses().get(index);
                    String title = decode(parts[3]);
                    double points = Double.parseDouble(parts[4]);
                    double possible = Double.parseDouble(parts[5]);
                    Assignment assignment;
                    switch (parts[2]) {
                        case "Exam": assignment = new Exam(title, points, possible); break;
                        case "Quiz": assignment = new Quiz(title, points, possible); break;
                        case "Homework": assignment = new Homework(title, points, possible); break;
                        case "Assignment": assignment = new Assignment(title, points, possible); break;
                        default: throw new IllegalArgumentException("Unknown assignment type.");
                    }
                    course.addAssignment(assignment);
                } else {
                    throw new IllegalArgumentException("Unrecognized record.");
                }
            } catch (IllegalArgumentException | IndexOutOfBoundsException ex) {
                throw new IOException("Invalid data on line " + (lineNumber + 1) + ".", ex);
            }
        }
        return loaded;
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
