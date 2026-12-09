# SoloTrack Implementation Manual

Prakrit Solanki | CSI 2300 | Team SoloTrack

## 1. Design and scope

SoloTrack is a non-modular JavaFX Maven project in the solotrack package. The interface delegates grade calculations, course ownership, and storage to separate classes. The final version keeps the equal-weight calculation from the progress report and finishes the proposed Exam, Quiz, and Homework subclasses. It adds per-course study minutes and local file storage.

There are eight main Java classes. No database, network service, or AI API is used. The application uses JavaFX controls and a CSS resource; Maven selects the JavaFX native dependencies for the host platform. Source/target compatibility is Java 17, and the build was checked on JDK 21.

## 2. Classes and responsibilities

- Assignment stores a private final title, earned points, and possible points. Its constructor validates input. getPercentage() performs the shared calculation, and getType() can be overridden.
- Exam, Quiz, and Homework extend Assignment. Each constructor calls super(...), and each class overrides getType(). They share the same scoring policy because assignment categories are not weighted.
- Course owns a private ArrayList of Assignment objects and an accumulated studyMinutes integer. It adds/removes assignments, calculates the mean percentage, and validates study-time increments.
- GradeTracker owns a private ArrayList of Course objects. It rejects duplicate course names, removes courses, and totals study minutes recursively.
- TrackerStorage writes and reads versioned UTF-8 files. It is a utility class with static save/load methods.
- StudentGradeTrackerApp extends JavaFX Application. It builds the screen, handles button events, manages selection, and shows validation and file errors.

The updated UML is in UML.md and UML.pdf. It shows private fields, public methods, inheritance, object ownership, and dependencies. The original Assignment and Course roles are retained. possiblePoints makes percentage calculation explicit; GradeTracker and TrackerStorage separate coordination and persistence from the GUI.

## 3. Encapsulation, inheritance, and polymorphism

Fields in the model are private. Assignment scores and course names are final after construction. List getters return copies, so calling clear() on a returned list cannot erase the stored records. Mutations go through add/remove methods.

Course stores all three assignment subclasses in one ArrayList<Assignment>. The table calls getType() on an Assignment reference. Java chooses the Exam, Quiz, or Homework override at runtime. TrackerStorage uses the same polymorphic call when saving the type. This is the project's concrete polymorphism example; the subclasses do not pretend to use different grade weights.

## 4. Calculations and course concepts

getPercentage() returns (points / possiblePoints) * 100. Course.calculateAverage() loops over the assignments, sums their percentages, and divides by the assignment count. Empty courses return 0.0 in the model; the interface separately displays No grades yet.

Study minutes are positive whole numbers. Course checks for integer overflow before adding minutes. GradeTracker.sumStudyMinutes(index) has a base case at the end of the list; otherwise it returns the current course's time plus the recursive result for the next index. A long result allows totals across courses to exceed one integer's range. Recursion here is intended for a small personal course list; a loop would be preferable for extremely large lists.

The application also uses conditions for validation and empty states, switches for assignment construction, arrays for assignment-type and table-column names, and loops for displaying and saving records. String operations include trim(), equalsIgnoreCase(), formatting, and record splitting.

## 5. Event and data flow

Add Course validates the input through GradeTracker, refreshes the course ListView, and selects the new course. Add Assignment obtains the selected Course, parses the scores, constructs the selected subclass, adds it to the model, and refreshes the table and average. Invalid input is caught and reported without adding an assignment.

Changing the selected course refreshes only the visible course data. Log Study Time updates the selected course and the combined total. Remove operations require a selected record and a confirmation dialog. The table uses ReadOnlyStringWrapper cell values rather than reflective PropertyValueFactory lookup.

Changes set a dirty flag and add an asterisk to the window title. Closing or opening a different file while dirty offers Save, Discard, and Cancel. Cancelling or failing a save aborts the pending action. A successful save clears the dirty flag.

## 6. Storage format and failure handling

The file begins with SOLOTRACK followed by a tab and the version number 1. A C record stores an encoded course name and study minutes. An A record stores the course index, assignment type, encoded title, earned points, and possible points. Text is Base64-encoded to preserve tabs, newlines, and Unicode; this is encoding, not encryption. Numeric values use locale-independent Java string conversion.

Save first writes a temporary file in the destination folder and then moves it to the chosen destination. It requests an atomic replacement and falls back to a regular replacement when atomic moves are unsupported. The temporary file is cleaned up afterward.

Load builds a new GradeTracker and validates records using the model constructors. An unsupported header, invalid index, unknown type, or invalid score becomes an IOException with a useful message. The GUI replaces the current tracker only after the entire load succeeds. There is no automatic startup load or background autosave.

## 7. Build, dependencies, and tests

pom.xml defines JavaFX Controls 21.0.2, the JavaFX Maven plugin, and JUnit 5. The Maven wrapper downloads Maven 3.9.9 on first use. nbactions.xml maps NetBeans Run to process-classes and javafx:run. The CSS file must remain under src/main/resources/solotrack.

Run sh ./mvnw test on macOS/Linux or mvnw.cmd test on Windows. TrackerTest covers calculations, validation, list protection, subclasses, study time, removal, storage round trips, invalid files, and replacing saved files. DashboardTest starts a headless JavaFX toolkit, fires real buttons, checks feedback/table values, tests a deletion confirmation, and captures the actual dashboard.

The test toolkit dependency is scoped to tests. A normal run uses the desktop JavaFX toolkit. Test results and specific remaining manual checks are recorded in Testing.md. Build output goes to target/ and is not committed.

## 8. Limits and useful next steps

The tracker uses equal weighting, manual saving, and local files. It does not include syllabus category weights, extra-credit scores above the maximum, deadlines, account login, cloud backup, or a dated study-session history. The current UI is desktop-sized. Useful extensions would be configurable category weights, editing existing scores, and more detailed study-session records.
