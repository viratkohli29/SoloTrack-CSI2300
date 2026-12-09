# SoloTrack User Manual

Prakrit Solanki | CSI 2300 | Team SoloTrack

## 1. Purpose and setup

SoloTrack keeps courses, assignment grades, and study minutes in one desktop window. It is for personal tracking, not an official transcript or a replacement for a syllabus grading policy.

Use a full JDK 17 or newer, preferably JDK 21. Download and extract the repository. In NetBeans, choose File > Open Project and select the folder containing pom.xml. Allow dependency downloads, then right-click the project and choose Run. The project includes its JavaFX dependencies and a NetBeans action mapping. You do not need a separate JavaFX SDK.

From a terminal in the project folder, run `sh ./mvnw javafx:run` on macOS/Linux or `mvnw.cmd javafx:run` on Windows. The first launch needs internet access for dependency downloads. Keep the folder structure intact.

## 2. Window layout

The left side lists courses and contains the course-name field. The selected course's average and study time appear at the top of the main panel. Below them are the assignment form, grade table, and study-time controls. Open, Save, and Save As are in the top-right corner. Feedback and combined study time appear at the bottom.

![Running SoloTrack dashboard](images/dashboard.png)

## 3. Add and select courses

Enter a course name such as CSI 2300 and click Add Course. The new course is selected automatically. Names are trimmed; a blank name is rejected. Duplicate names are rejected without regard to capitalization. Select another course in the left list to view its grades. Each course keeps its own data.

To remove a course, select it and click Remove Selected Course. Confirm only if you want to remove that course, all its assignments, and its study time. Cancel leaves it unchanged.

## 4. Record a grade

Enter an assignment title. Choose Exam, Quiz, or Homework. Enter the earned points and possible points, then click Add Assignment. Earned points must be a finite number from zero through the possible points. Possible points must be a finite number greater than zero. Use a decimal point for fractional scores, such as 8.5. Extra credit above the maximum is not supported.

A successful entry adds a row, updates the average, and clears the title and point fields. The assignment type remains selected for the next entry. An invalid entry displays a red message and does not add a row. Correct the input and try again.

To delete a grade, select its row, click Remove Selected Assignment, and confirm. The average is recalculated. To correct a score, remove the incorrect row and add it again; there is no inline editing.

## 5. Understand the average

Each assignment contributes equally. Quiz 1 with 18/20 is 90%, and Exam 1 with 40/50 is 80%. Their mean is (90 + 80) / 2 = 85%. Add Homework 1 with 10/10, and the average becomes (90 + 80 + 100) / 3 = 90%.

The program does not add all earned points and divide by all possible points. It does not apply category weights. The rule is printed below the table. A course without assignments shows No grades yet; a recorded 0/10 correctly produces 0.00%.

## 6. Track study time

Select a course, enter a positive whole number of minutes, and click Log Study Time. Entering 30 and later 15 gives that course 45 minutes. Zero, negative values, fractional minutes, and nonnumeric input are rejected. The footer totals study minutes across all courses. Study time does not affect grades. Individual study-session dates and edits are not tracked.

## 7. Save and reopen

Click Save and choose a filename such as my-grades.solotrack. Later Save clicks update that file. Save As writes the current data to a different file and makes it the active save location. Choose the .solotrack extension when entering the filename.

Open lets you choose an existing file. Opening a valid file replaces the current course list. If the current work is unsaved, choose Save, Discard, or Cancel. A failed save or cancelled Save dialog prevents the pending Open/Close action. A failed Open displays an error and keeps the current data.

The title asterisk marks unsaved changes. Save before exiting. The app starts empty at the next launch; choose Open to restore your file. The sample data is fictional.

## 8. Troubleshooting

- No course selected: add or select a course before recording grades or study time.
- Numeric input error: remove symbols such as % or commas, and enter plain numbers.
- JavaFX packages missing: open the entire Maven project; do not run a copied class by itself.
- Maven cannot find Java: choose a full JDK in NetBeans or correct JAVA_HOME. JDK 21 is recommended.
- First build cannot download dependencies: check the internet connection and retry after it is restored.
- Could not open/save: check the chosen file and folder permissions. A malformed or unsupported file is not loaded.
- Small window: maximize it. The dashboard is designed for a desktop-sized window of roughly 1140 by 900 pixels.
