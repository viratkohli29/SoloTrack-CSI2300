package solotrack;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/** JavaFX event handlers connect the input controls to the tracker model. */
public class StudentGradeTrackerApp extends Application {
    private GradeTracker tracker = new GradeTracker();
    private final ListView<Course> courseList = new ListView<>();
    private final TableView<Assignment> assignmentTable = new TableView<>();
    private final TextField courseName = field("Course name, e.g. CSI 2300", "courseName");
    private final TextField assignmentTitle = field("Assignment title", "assignmentTitle");
    private final TextField earned = field("Earned", "earned");
    private final TextField possible = field("Possible", "possible");
    private final TextField minutes = field("Minutes", "minutes");
    private final ChoiceBox<String> type = new ChoiceBox<>();
    private final Label courseHeading = new Label("Select or add a course");
    private final Label average = new Label("No grades yet");
    private final Label courseStudy = new Label("Study time: 0 min");
    private final Label overview = new Label();
    private final Label status = new Label("Add a course to get started, or open a saved file.");
    private boolean dirty;
    private File currentFile;
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        Label brand = new Label("SoloTrack");
        brand.getStyleClass().add("brand");
        Label subtitle = new Label("Student Study & Grade Tracker");
        subtitle.getStyleClass().add("muted");
        VBox branding = new VBox(3, brand, subtitle);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button open = button("Open", "open", () -> openFile());
        Button save = button("Save", "save", () -> saveFile(false));
        Button saveAs = button("Save As", "saveAs", () -> saveFile(true));
        HBox toolbar = new HBox(10, branding, spacer, open, save, saveAs);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar");

        Label coursesTitle = new Label("MY COURSES");
        coursesTitle.getStyleClass().add("section-title");
        courseList.setId("courseList");
        courseList.setPlaceholder(new Label("No courses added"));
        courseList.getSelectionModel().selectedItemProperty().addListener((obs, before, after) -> refreshCourse());
        VBox.setVgrow(courseList, Priority.ALWAYS);
        Button addCourse = button("Add Course", "addCourse", () -> addCourse());
        addCourse.getStyleClass().add("primary");
        addCourse.setMaxWidth(Double.MAX_VALUE);
        Button removeCourse = button("Remove Selected Course", "removeCourse", () -> removeCourse());
        removeCourse.setMaxWidth(Double.MAX_VALUE);
        VBox sidebar = new VBox(12, coursesTitle, courseList, courseName, addCourse, removeCourse);
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(220);
        sidebar.getStyleClass().add("card");

        courseHeading.getStyleClass().add("heading");
        courseHeading.setId("courseHeading");
        average.getStyleClass().add("average");
        average.setId("average");
        courseStudy.setId("courseStudy");
        VBox summary = new VBox(5, courseHeading, average, courseStudy);
        summary.getStyleClass().add("card");

        String[] types = {"Exam", "Quiz", "Homework"};
        type.getItems().addAll(types);
        type.setValue("Homework");
        type.setId("assignmentType");
        type.setMaxWidth(Double.MAX_VALUE);
        GridPane form = new GridPane();
        form.setHgap(12); form.setVgap(8);
        form.addRow(0, new Label("Assignment title"), new Label("Type"), new Label("Earned points"), new Label("Possible points"));
        form.addRow(1, assignmentTitle, type, earned, possible);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(i == 0 ? 40 : 20);
            form.getColumnConstraints().add(column);
        }
        earned.setPrefColumnCount(6); possible.setPrefColumnCount(6);
        Button addAssignment = button("Add Assignment", "addAssignment", () -> addAssignment());
        addAssignment.getStyleClass().add("primary");
        VBox assignmentEntry = new VBox(12, new Label("RECORD A GRADE"), form, addAssignment);
        assignmentEntry.getStyleClass().add("card");

        setupTable();
        Button removeAssignment = button("Remove Selected Assignment", "removeAssignment", () -> removeAssignment());
        Label rule = new Label("Average = mean of assignment percentages. Every assignment has equal weight.");
        rule.setWrapText(true); rule.getStyleClass().add("muted");
        VBox grades = new VBox(10, assignmentTable, removeAssignment, rule);
        grades.getStyleClass().add("card");
        VBox.setVgrow(assignmentTable, Priority.ALWAYS);
        VBox.setVgrow(grades, Priority.ALWAYS);

        minutes.setPrefColumnCount(7);
        Button logStudy = button("Log Study Time", "logStudy", () -> logStudy());
        HBox studyEntry = new HBox(12, new Label("Study minutes for selected course:"), minutes, logStudy);
        studyEntry.setAlignment(Pos.CENTER_LEFT);
        studyEntry.getStyleClass().add("card");
        VBox main = new VBox(14, summary, assignmentEntry, grades, studyEntry);
        HBox.setHgrow(main, Priority.ALWAYS);
        HBox content = new HBox(18, sidebar, main);
        content.setPadding(new Insets(20, 24, 14, 24));

        status.setId("status"); status.setWrapText(true);
        overview.getStyleClass().add("muted"); overview.setId("overview");
        VBox footer = new VBox(5, status, overview);
        footer.setPadding(new Insets(0, 24, 18, 24));
        BorderPane root = new BorderPane(content, toolbar, null, footer, null);
        Scene scene = new Scene(root, 1140, 900);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("style.css")).toExternalForm());
        stage.setScene(scene);
        stage.setMinWidth(1020); stage.setMinHeight(860);
        stage.setOnCloseRequest(event -> { if (!confirmDiscard()) event.consume(); });
        updateWindowTitle(); refreshCourse();
        stage.show();
    }

    private void setupTable() {
        assignmentTable.setId("assignmentTable");
        assignmentTable.setMinHeight(160);
        assignmentTable.setPrefHeight(220);
        assignmentTable.setPlaceholder(new Label("No assignments in this course yet."));
        String[] titles = {"Assignment", "Type", "Earned", "Possible", "Percentage"};
        for (int i = 0; i < titles.length; i++) {
            final int columnIndex = i;
            TableColumn<Assignment, String> column = new TableColumn<>(titles[i]);
            column.setCellValueFactory(cell -> {
                Assignment assignment = cell.getValue();
                String value;
                switch (columnIndex) {
                    case 0: value = assignment.getTitle(); break;
                    case 1: value = assignment.getType(); break; // Polymorphic call.
                    case 2: value = number(assignment.getPoints()); break;
                    case 3: value = number(assignment.getPossiblePoints()); break;
                    default: value = number(assignment.getPercentage()) + "%";
                }
                return new ReadOnlyStringWrapper(value);
            });
            column.setPrefWidth(i == 0 ? 230 : 105);
            assignmentTable.getColumns().add(column);
        }
        assignmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private void addCourse() {
        try {
            Course added = tracker.addCourse(courseName.getText());
            courseList.getItems().setAll(tracker.getCourses());
            courseList.getSelectionModel().select(added);
            courseName.clear(); changed("Course added.");
        } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
    }

    private Course selectedCourse() {
        Course course = courseList.getSelectionModel().getSelectedItem();
        if (course == null) throw new IllegalArgumentException("Select or add a course first.");
        return course;
    }

    private void addAssignment() {
        try {
            Course course = selectedCourse();
            double points = Double.parseDouble(earned.getText().trim());
            double max = Double.parseDouble(possible.getText().trim());
            Assignment assignment;
            switch (type.getValue()) {
                case "Exam": assignment = new Exam(assignmentTitle.getText(), points, max); break;
                case "Quiz": assignment = new Quiz(assignmentTitle.getText(), points, max); break;
                default: assignment = new Homework(assignmentTitle.getText(), points, max);
            }
            course.addAssignment(assignment);
            assignmentTitle.clear(); earned.clear(); possible.clear();
            changed("Assignment added. Course average updated.");
        } catch (NumberFormatException ex) {
            error("Enter numeric earned and possible points, using a decimal point if needed.");
        } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
    }

    private void logStudy() {
        try {
            selectedCourse().addStudyMinutes(Integer.parseInt(minutes.getText().trim()));
            minutes.clear(); changed("Study time recorded.");
        } catch (NumberFormatException ex) {
            error("Enter a positive whole number of study minutes.");
        } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
    }

    private void removeAssignment() {
        try {
            Course course = selectedCourse();
            Assignment assignment = assignmentTable.getSelectionModel().getSelectedItem();
            if (assignment == null) throw new IllegalArgumentException("Select an assignment row to remove.");
            if (confirm("Remove assignment?", "Remove " + assignment.getTitle() + "?")) {
                course.removeAssignment(assignment); changed("Assignment removed.");
            }
        } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
    }

    private void removeCourse() {
        try {
            Course course = selectedCourse();
            if (confirm("Remove course?", "Remove " + course.getCourseName() + " and all its grades and study time?")) {
                tracker.removeCourse(course);
                courseList.getItems().setAll(tracker.getCourses());
                if (!courseList.getItems().isEmpty()) courseList.getSelectionModel().selectFirst();
                changed("Course removed.");
            }
        } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
    }

    private void refreshCourse() {
        Course course = courseList.getSelectionModel().getSelectedItem();
        assignmentTable.getItems().clear();
        if (course == null) {
            courseHeading.setText("Select or add a course"); average.setText("No grades yet");
            courseStudy.setText("Study time: 0 min");
        } else {
            courseHeading.setText(course.getCourseName());
            assignmentTable.getItems().setAll(course.getAssignments());
            average.setText(course.getAssignments().isEmpty() ? "No grades yet"
                    : "Course average: " + number(course.calculateAverage()) + "%");
            courseStudy.setText("Study time: " + course.getStudyMinutes() + " min");
        }
        overview.setText(tracker.getCourses().size() + " courses  |  Total study time: "
                + tracker.getTotalStudyMinutes() + " min  |  Save to keep your changes.");
    }

    private void changed(String message) {
        dirty = true; refreshCourse(); updateWindowTitle();
        status.setStyle("-fx-text-fill: #216241;"); status.setText(message);
    }

    private void error(String message) {
        status.setStyle("-fx-text-fill: #a2232c;"); status.setText(message);
    }

    private void updateWindowTitle() {
        if (stage != null) stage.setTitle("SoloTrack - Student Study & Grade Tracker"
                + (currentFile == null ? "" : " - " + currentFile.getName()) + (dirty ? " *" : ""));
    }

    private FileChooser chooser(String title) {
        FileChooser chooser = new FileChooser(); chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SoloTrack files", "*.solotrack"));
        chooser.setInitialFileName("my-grades.solotrack");
        return chooser;
    }

    private boolean saveFile(boolean saveAs) {
        File target = currentFile;
        if (saveAs || target == null) {
            target = chooser("Save SoloTrack data").showSaveDialog(stage);
            if (target == null) return false;
        }
        try {
            TrackerStorage.save(tracker, target.toPath());
            currentFile = target; dirty = false; updateWindowTitle();
            status.setStyle("-fx-text-fill: #216241;"); status.setText("Saved to " + target.getAbsolutePath());
            return true;
        } catch (IOException ex) { error("Could not save: " + ex.getMessage()); return false; }
    }

    private void openFile() {
        if (!confirmDiscard()) return;
        File source = chooser("Open SoloTrack data").showOpenDialog(stage);
        if (source == null) return;
        try {
            GradeTracker loaded = TrackerStorage.load(source.toPath());
            tracker = loaded; currentFile = source; dirty = false;
            courseList.getItems().setAll(tracker.getCourses());
            if (!courseList.getItems().isEmpty()) courseList.getSelectionModel().selectFirst();
            courseName.clear(); assignmentTitle.clear(); earned.clear(); possible.clear(); minutes.clear();
            refreshCourse(); updateWindowTitle();
            status.setStyle("-fx-text-fill: #216241;"); status.setText("Opened " + source.getName());
        } catch (IOException ex) { error("Could not open: " + ex.getMessage()); }
    }

    /** A save failure or cancelled dialog must prevent the pending close/open action. */
    private boolean confirmDiscard() {
        if (!dirty) return true;
        ButtonType save = new ButtonType("Save");
        ButtonType discard = new ButtonType("Discard");
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Save your changes first?", save, discard, ButtonType.CANCEL);
        alert.initOwner(stage); alert.setTitle("Unsaved changes"); alert.setHeaderText("You have unsaved changes.");
        ButtonType answer = alert.showAndWait().orElse(ButtonType.CANCEL);
        if (answer == save) return saveFile(false);
        return answer == discard;
    }

    private boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(stage); alert.setTitle(title); alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private static TextField field(String prompt, String id) {
        TextField field = new TextField(); field.setPromptText(prompt); field.setId(id); return field;
    }
    private static Button button(String title, String id, Runnable action) {
        Button button = new Button(title); button.setId(id); button.setOnAction(event -> action.run()); return button;
    }
    private static String number(double value) { return String.format(Locale.US, "%.2f", value); }
    public static void main(String[] args) { launch(args); }
}
