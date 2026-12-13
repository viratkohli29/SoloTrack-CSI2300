# SoloTrack: Student Study & Grade Tracker

**Prakrit Solanki | Team SoloTrack | CSI 2300 | Fall 2026**

SoloTrack is a JavaFX desktop application for keeping course grades and study time in one place. Add a course, record exams, quizzes, and homework, and see the course average update. Each course keeps its own assignments and study minutes. Data can be saved to a local file and reopened later.

![Running SoloTrack application](docs/images/dashboard.png)

## Features

- Add courses; reject blank and duplicate course names.
- Record Exam, Quiz, and Homework scores with input validation.
- View assignment percentages and the selected course's average.
- Log study minutes for each course and see a combined total.
- Remove a selected assignment or course after confirmation.
- Save, Save As, and Open local `.solotrack` files.
- Warn before closing or opening another file with unsaved changes.

## How grades are calculated

Each assignment has **equal weight**, as in the progress submission. First convert each score to a percentage, then average those percentages. For example, 18/20 = 90% and 40/50 = 80%; the course average is **85%**. Adding 10/10 makes the average **90%**. This is not a weighted university grade calculator. An empty course shows **No grades yet** rather than a misleading grade.

## Requirements

- A full **JDK 17 or newer**; JDK 21 is the recommended version for this project.
- Internet access for the first build to download Maven, JavaFX, and test dependencies.
- A desktop session to display the application.

JavaFX is included through Maven dependencies. Do not manually download a separate JavaFX SDK or add module-path flags in NetBeans. The Maven wrapper is included, so a separate Maven installation is unnecessary.

## Run in Apache NetBeans

1. Download the repository using **Code > Download ZIP** and extract it, or clone it.
2. Open NetBeans and choose **File > Open Project**.
3. Select the extracted project folder containing `pom.xml`. It is a Maven project.
4. Let Maven download dependencies. If NetBeans asks for a Java platform, select a full JDK, preferably JDK 21.
5. Right-click the project and choose **Run**. The included `nbactions.xml` runs `javafx:run`.
6. If an older NetBeans setup ignores that action mapping, right-click the project, choose **Run Maven > Goals**, and enter `javafx:run`.

Open the whole project. Do not create a new project and paste the classes into the default package: the files use the `solotrack` package and include a CSS resource.

## Run from a terminal

From the project folder on macOS or Linux:

```sh
sh ./mvnw javafx:run
```

On Windows Command Prompt:

```bat
mvnw.cmd javafx:run
```

On macOS, the included `run.command` runs the same command. If Finder will not execute it, use Terminal or NetBeans instead. Check `java -version` and `JAVA_HOME` if the wrapper cannot find a JDK.

## Use the application

1. Add `CSI 2300` using the course-name field and **Add Course**.
2. Enter a title, choose the assignment type, and enter earned and possible points.
3. Click **Add Assignment**. The row and course average update.
4. Enter a positive whole number in the study-minutes field and click **Log Study Time**.
5. Use **Save** to select a `.solotrack` file. Use **Open** to load it later.

The application starts empty; it does not silently load a previous file. For a quick example, open `examples/demo.solotrack`. The demo contains fictional data and is not an actual academic record.

## Documentation

- [User manual](docs/User_Manual.md) ([PDF](docs/User_Manual.pdf))
- [Implementation manual](docs/Implementation_Manual.md) ([PDF](docs/Implementation_Manual.pdf))
- [Updated UML](docs/UML.md) and [printable diagram](docs/UML.pdf)
- [Presentation and demo guide](docs/Demo_Guide.md) ([PDF](docs/Demo_Guide.pdf))
- [Test results and limitations](docs/Testing.md)

## Final presentation submission

Prof. Yeddula approved a recorded presentation and requested the slides with the final submission.

- [PowerPoint slides](presentation/SoloTrack_Presentation.pptx)
- [PDF slides](presentation/SoloTrack_Presentation.pdf)
- [Recording script](presentation/Recording_Script.md) ([PDF](presentation/Recording_Script.pdf))
- [Submission checklist](docs/Submission_Checklist.md)

The narrated recording is pending. Its viewing link will be added after recording and upload. The optional peer-grading sheet will be submitted privately through Moodle after watching the classmates' recordings.

## Test

```sh
sh ./mvnw test
```

On Windows use `mvnw.cmd test`. The suite includes model, storage, and headless JavaFX control tests. The headless toolkit is a test dependency only; normal application runs use the desktop JavaFX toolkit. The JavaFX warning about an unnamed module during headless tests is expected for this non-modular project.

## Project structure

```text
src/main/java/solotrack/    Java source classes
src/main/resources/solotrack/style.css
src/test/java/solotrack/    Automated tests
docs/                      Manuals, UML, and demo guide
examples/demo.solotrack     Fictional sample data
pom.xml                    Dependencies and JavaFX run configuration
mvnw, mvnw.cmd, .mvn/       Maven wrapper
nbactions.xml              NetBeans Run/Test actions
```

## Limits

Assignments are equally weighted. Category weights, extra-credit scores above the possible points, due-date planning, accounts, and cloud sync are not implemented. Saving is manual, not automatic. Base64 is used only to safely store text in the file format; it is not encryption. Data stays in the file location chosen by the user.
