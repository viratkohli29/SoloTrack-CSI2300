# SoloTrack Presentation and Demo Guide

Prakrit Solanki | CSI 2300 | Team SoloTrack

## Before joining Zoom

The supplied schedule lists SoloTrack fifth in the December 9, noon-2:20 p.m. HyFlex group. It gives a session window, not an individual start time. Join at the session start unless the instructor gives a different instruction. Check Moodle for the actual Zoom link and any newer announcement.

Download the repository and run the application before class. Allow dependency downloads to finish. Save a practice file outside the repository and check that it reopens. Keep this guide, the UML, and the repository page ready. Put Zoom and the app on the screen you will share, close unrelated windows, and check text readability. Follow the instructor's peer-grading instructions and do not grade yourself.

The project directions allocate about five minutes for explanation and five minutes for a live demo. The following is a practice outline, not a claim that a rehearsal has already been completed.

## Presentation: about five minutes

### 0:00-1:00 - Problem and usefulness

“My project is SoloTrack, a Student Study and Grade Tracker. The idea is to give a student one place to record grades from different courses and keep track of study time. A student can add courses, enter exams, quizzes, and homework, and see the course average update. It is for personal tracking, so it does not replace the instructor's gradebook.”

Point to the left course list, assignment form, grade table, and study-time controls.

### 1:00-2:00 - Features and calculation

“The main workflow is to select a course, enter an assignment score, and review the result. Grades and study minutes are kept separately for each course. There are also Open and Save buttons so the data can be reused later. The calculation gives every assignment equal weight. A 90% quiz and an 80% exam make an 85% course average, even though their point totals are different.”

Explain that weighted syllabus categories and extra-credit scores above the maximum are outside the current version.

### 2:00-3:30 - Class design

Show docs/UML.pdf or the UML section in GitHub. Explain that Assignment contains the shared score data, and Exam, Quiz, and Homework extend it. Course owns the assignment list. GradeTracker manages courses, TrackerStorage handles files, and StudentGradeTrackerApp handles the interface.

“Course stores Assignment references, including the three subclasses. When the table calls getType(), the appropriate subclass method runs. That is the polymorphism example.”

### 3:30-5:00 - Implementation and learning

Show the getPercentage() and calculateAverage() methods briefly. Explain input validation, the ArrayLists, and the recursive study-time total. Show the tests or testing report if time allows.

Suggested point to explain in your own words: separating the model from JavaFX makes grade calculations testable without clicking through the whole interface. Be prepared to explain any code you show and follow the course policy on acknowledging assistance.

## Live demo: about five minutes

1. Start with an empty app. Add CSI 2300.
2. Add Quiz 1, type Quiz, earned 18, possible 20. Point out 90.00%.
3. Add Exam 1, type Exam, earned 40, possible 50. Point out the 85.00% average.
4. Try an invalid score: title Bad score, earned 21, possible 20. Show the error and confirm no row was added.
5. Correct that entry to Homework 1, type Homework, earned 10, possible 10. The average becomes 90.00%.
6. Log 45 study minutes. Add MTH 1554 and log 30 minutes there. Show the combined 75 minutes, then switch back to CSI 2300 to show the grades are separate.
7. Save to a new file in Documents. Reopen it and confirm the data returns. Use a practice file; avoid displaying private folders while screen sharing.
8. Select Homework 1, remove it, and confirm. Show that the CSI average returns to 85.00%. Save again if you want to retain that change.

If running short on time, prioritize course creation, valid/invalid grades, the calculation, and Save/Open. The sample file examples/demo.solotrack can restore the prepared data if you need a backup. The screenshot in the README is from the actual running application, not a mockup.

## Likely questions and short answers

- Why inheritance? The types share score fields and validation; each subclass identifies its type through an overridden method.
- Where is polymorphism? The course stores subclasses as Assignment references, and the table/storage calls getType() on those references.
- How is the average computed? Average the individual percentages, not the raw point totals. Every assignment has equal weight.
- What happens with no assignments? The model returns 0.0, but the UI displays No grades yet.
- What prevents divide-by-zero? The Assignment constructor requires possible points greater than zero; the course checks whether its list is empty.
- Where is recursion? GradeTracker.sumStudyMinutes() adds the current course's minutes to the recursive sum of the remaining courses, ending at the list size.
- What happens if a saved file is damaged? Loading builds a separate model. Errors are reported, and the current model is replaced only after a successful load.
- Does it save automatically? No. Save is manual; an asterisk and a close/open warning indicate unsaved changes.
- What would you add next? Syllabus category weights, score editing, and dated study-session records.

## Final submission

Submit the repository URL shown at the top of its GitHub page to Moodle. The repository must contain the source, README, and both manuals. Open the repository while signed out or in a private browser window to check that the public files are visible. Do not submit only an individual Java class or the sample data file.
