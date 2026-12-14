# SoloTrack: Student Study & Grade Tracker

Prakrit Solanki — CSI 2300, Fall 2026

SoloTrack is a JavaFX desktop application for tracking course grades and study time. Each course stores its own exams, quizzes, homework, and study minutes. Records can be saved to a local `.solotrack` file and opened later.

## Features

- Add and remove courses.
- Record exams, quizzes, and homework with score validation.
- View assignment percentages and the selected course's average.
- Log study time by course and view the combined total.
- Save and open records, with warnings for unsaved changes.

Each assignment has equal weight. For example, 18/20 (90%) and 40/50 (80%) give a course average of 85%. Category weighting and extra credit are not supported. Saving is manual.

## Run in NetBeans

1. Download and extract the repository ZIP, or clone the repository.
2. In NetBeans, choose **File > Open Project** and select the folder containing `pom.xml`.
3. Use a full JDK 17 or newer; JDK 21 is recommended. Allow Maven to download dependencies on the first build.
4. Right-click the project and choose **Run**. If needed, choose **Run Maven > Goals** and enter `javafx:run`.

JavaFX and the Maven wrapper are included in the project configuration.

From a terminal on macOS or Linux:

```sh
sh ./mvnw javafx:run
```

On Windows:

```bat
mvnw.cmd javafx:run
```

## Use

Add a course, enter an assignment title and type, and supply earned and possible points. Click **Add Assignment** to update the grade table and average. Enter a positive whole number to log study minutes. Use **Save** to keep your work and **Open** to load a saved file. The application starts empty; `examples/demo.solotrack` provides sample data.

## Manuals and presentation

- [User manual](docs/User_Manual.pdf)
- [Implementation manual](docs/Implementation_Manual.pdf)
- [UML class diagram](docs/UML.pdf)
- [Presentation slides (PowerPoint)](presentation/SoloTrack_Presentation.pptx)
- [Presentation slides (PDF)](presentation/SoloTrack_Presentation.pdf)
- [Testing notes](docs/Testing.md)

## Tests

```sh
sh ./mvnw test
```

On Windows, use `mvnw.cmd test`. Tests cover the model, file storage, and JavaFX controls.
