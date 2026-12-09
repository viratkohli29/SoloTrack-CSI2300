# Final UML class diagram

The final design keeps Assignment, its three subclasses, Course, and the JavaFX application from the proposal. GradeTracker and TrackerStorage separate multi-course coordination and local saving from the interface.

```mermaid
classDiagram
    direction TB
    class Assignment {
        -String title
        -double points
        -double possiblePoints
        +Assignment(String title, double points, double possiblePoints)
        +getTitle() String
        +getPoints() double
        +getPossiblePoints() double
        +getPercentage() double
        +getType() String
        +toString() String
    }
    class Exam {
        +Exam(String title, double points, double possiblePoints)
        +getType() String
    }
    class Quiz {
        +Quiz(String title, double points, double possiblePoints)
        +getType() String
    }
    class Homework {
        +Homework(String title, double points, double possiblePoints)
        +getType() String
    }
    class Course {
        -String courseName
        -ArrayList~Assignment~ assignments
        -int studyMinutes
        +Course(String courseName)
        +getCourseName() String
        +getAssignments() ArrayList~Assignment~
        +getStudyMinutes() int
        +addAssignment(Assignment assignment) void
        +removeAssignment(Assignment assignment) void
        +calculateAverage() double
        +addStudyMinutes(int minutes) void
        +toString() String
    }
    class GradeTracker {
        -ArrayList~Course~ courses
        +getCourses() ArrayList~Course~
        +addCourse(String name) Course
        +removeCourse(Course course) void
        +getTotalStudyMinutes() long
        -sumStudyMinutes(int index) long
    }
    class TrackerStorage {
        -String HEADER
        +save(GradeTracker tracker, Path destination)$ void
        +load(Path source)$ GradeTracker
        -encode(String value)$ String
        -decode(String value)$ String
    }
    class StudentGradeTrackerApp {
        -GradeTracker tracker
        -boolean dirty
        -File currentFile
        +start(Stage stage) void
        +main(String[] args)$ void
        -addCourse() void
        -addAssignment() void
        -logStudy() void
        -refreshCourse() void
        -saveFile(boolean saveAs) boolean
        -openFile() void
        -confirmDiscard() boolean
    }
    Assignment <|-- Exam
    Assignment <|-- Quiz
    Assignment <|-- Homework
    GradeTracker "1" *-- "0..*" Course : owns
    Course "1" *-- "0..*" Assignment : owns
    StudentGradeTrackerApp --> GradeTracker : updates
    StudentGradeTrackerApp ..> TrackerStorage : saves and opens
    TrackerStorage ..> GradeTracker : reads and writes
```

The application extends JavaFX Application (an external framework class). GUI fields and helper methods are summarized here to keep the diagram readable; the implementation manual and source give the complete details. A filled diamond indicates ownership, a triangle indicates inheritance, and a dashed arrow indicates a dependency.
