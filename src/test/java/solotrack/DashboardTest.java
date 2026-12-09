package solotrack;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Exercises real JavaFX controls using a headless software-rendering toolkit. */
class DashboardTest {
    @BeforeAll static void startToolkit() throws Exception {
        System.setProperty("glass.platform", "Monocle");
        System.setProperty("monocle.platform", "Headless");
        System.setProperty("prism.order", "sw");
        System.setProperty("headless.geometry", "1400x1000-32");
        CountDownLatch ready = new CountDownLatch(1);
        Platform.startup(ready::countDown);
        assertTrue(ready.await(20, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
    }
    @AfterAll static void stopToolkit() { Platform.exit(); }

    @Test void drivesDashboardAndCapturesRealApplication() throws Exception {
        fx(() -> {
            try {
                Stage stage = new Stage();
                new StudentGradeTrackerApp().start(stage);
                Scene scene = stage.getScene();
                press(scene, "addAssignment");
                assertTrue(label(scene, "status").contains("course first"));
                text(scene, "courseName", " CSI 2300 "); press(scene, "addCourse");
                assertEquals("CSI 2300", label(scene, "courseHeading"));
                assertEquals("", field(scene, "courseName").getText());
                text(scene, "courseName", "csi 2300"); press(scene, "addCourse");
                assertTrue(label(scene, "status").contains("already exists"));
                text(scene, "assignmentTitle", "Bad"); text(scene, "earned", "abc");
                text(scene, "possible", "20"); press(scene, "addAssignment");
                assertTrue(label(scene, "status").contains("numeric"));
                text(scene, "earned", "21"); press(scene, "addAssignment");
                assertTrue(label(scene, "status").contains("between"));
                text(scene, "earned", "NaN"); press(scene, "addAssignment");
                assertTrue(label(scene, "status").contains("between"));
                add(scene, "Quiz 1", "Quiz", "18", "20");
                add(scene, "Exam 1", "Exam", "40", "50");
                assertEquals("Course average: 85.00%", label(scene, "average"));
                add(scene, "Homework 1", "Homework", "10", "10");
                assertEquals("Course average: 90.00%", label(scene, "average"));
                text(scene, "minutes", "-5"); press(scene, "logStudy");
                assertTrue(label(scene, "status").contains("positive"));
                text(scene, "minutes", "45"); press(scene, "logStudy");
                assertEquals("Study time: 45 min", label(scene, "courseStudy"));
                text(scene, "courseName", "MTH 1554"); press(scene, "addCourse");
                assertEquals("No grades yet", label(scene, "average"));
                text(scene, "minutes", "30"); press(scene, "logStudy");
                ListView<?> courses = (ListView<?>) scene.lookup("#courseList");
                courses.getSelectionModel().select(0);
                assertEquals("Course average: 90.00%", label(scene, "average"));
                assertTrue(label(scene, "overview").contains("75 min"));
                assertTrue(stage.getTitle().endsWith("*"));
                scene.getRoot().applyCss(); scene.getRoot().layout();
                capture(scene, "dashboard.png");
                TableView<?> table = (TableView<?>) scene.lookup("#assignmentTable");
                assertEquals(3, table.getItems().size());
                assertEquals("Exam", ((Assignment)table.getItems().get(1)).getType());
                // Schedule OK inside the confirmation dialog's nested event loop.
                table.getSelectionModel().select(2);
                Platform.runLater(() -> {
                    for (var window : javafx.stage.Window.getWindows()) {
                        if (window instanceof Stage popup && popup != stage) {
                            var pane = popup.getScene().getRoot().lookup(".dialog-pane");
                            if (pane instanceof DialogPane dialog) {
                                ((Button)dialog.lookupButton(ButtonType.OK)).fire();
                                break;
                            }
                        }
                    }
                });
                press(scene, "removeAssignment");
                assertEquals("Course average: 85.00%", label(scene, "average"));
                assertEquals(2, table.getItems().size());
                stage.hide();
            } catch (Exception ex) { throw new RuntimeException(ex); }
        });
    }

    private static TextField field(Scene scene, String id) { return (TextField)scene.lookup("#" + id); }
    private static void text(Scene scene, String id, String value) { field(scene, id).setText(value); }
    private static void press(Scene scene, String id) { ((Button)scene.lookup("#" + id)).fire(); }
    private static String label(Scene scene, String id) { return ((Label)scene.lookup("#" + id)).getText(); }
    @SuppressWarnings("unchecked")
    private static void add(Scene scene, String title, String type, String earned, String possible) {
        text(scene, "assignmentTitle", title);
        ((ChoiceBox<String>)scene.lookup("#assignmentType")).setValue(type);
        text(scene, "earned", earned); text(scene, "possible", possible); press(scene, "addAssignment");
        assertTrue(label(scene, "status").startsWith("Assignment added"));
    }
    private static void capture(Scene scene, String name) throws Exception {
        WritableImage snapshot = scene.snapshot(null);
        int width = (int)snapshot.getWidth(), height = (int)snapshot.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            image.setRGB(x, y, snapshot.getPixelReader().getArgb(x, y));
        }
        Path folder = Path.of("target", "screenshots"); Files.createDirectories(folder);
        ImageIO.write(image, "png", folder.resolve(name).toFile());
    }
    private static void fx(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task); task.get(25, TimeUnit.SECONDS);
    }
}
