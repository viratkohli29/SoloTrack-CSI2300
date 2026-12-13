# SoloTrack Recording Script

Prakrit Solanki | CSI 2300

## Set up before recording

Open SoloTrack_Presentation.pptx or the PDF slide deck. Open the application in NetBeans and run it once before recording. Keep this script on another screen or print it. Use a practice save location that you can show on screen.

On your Mac, press Command + Shift + 5. In Options, select your microphone and save location. Choose Record Entire Screen or Record Selected Portion, then click Record. Present the slides, switch to the application, and continue speaking. Stop with the recording icon in the menu bar or Command + Control + Escape. Play back the result to check the voice and the visible app.

Aim for approximately ten minutes, with about five minutes on the slides and five on the application. Use your own voice. Review the explanation so it matches what you understand and can demonstrate.

## Slides, about five minutes

### Slide 1. SoloTrack

Hi everyone, I’m Prakrit Solanki, and my project is SoloTrack, a Student Study and Grade Tracker. The idea is to keep course grades and study time together in one desktop application. A student can add courses, record scores, and check the average without recalculating it after every assignment.

I’ll explain the main features and the Java class design, then demonstrate the application.

### Slide 2. What the application does

The course list keeps each class separate. When I select a course, I see its assignments, average, and study minutes. The assignment form accepts exams, quizzes, and homework, with earned and possible points.

I can remove a mistaken entry after confirming the deletion. I can also save the tracker to a local file and reopen it later. Study minutes accumulate for the selected course, and the footer shows the total across courses.

### Slide 3. How the course average works

Each assignment has equal weight. The program first converts the score to a percentage. For example, an eighteen out of twenty quiz is ninety percent. A forty out of fifty exam is eighty percent. The average of those percentages is eighty-five percent.

Adding a ten out of ten homework assignment makes the average ninety percent. The rule is shown below the grade table. This version uses equal weighting throughout. Configurable syllabus weights would be a future improvement.

### Slide 4. Classes, inheritance, and polymorphism

Assignment holds the title and score fields, validates them, and calculates the percentage. Exam, Quiz, and Homework extend Assignment and override getType. Course keeps the assignments in an ArrayList of Assignment references.

When the table calls getType on an Assignment reference, Java uses the override for that object’s actual type. That is the polymorphism example. The subclasses share the same percentage calculation. GradeTracker manages the course list, TrackerStorage handles files, and StudentGradeTrackerApp handles JavaFX events. The full UML is included with the implementation manual.

### Slide 5. Validation and saving

The model rejects blank names, invalid scores, and zero possible points. The interface also handles text that cannot be parsed as a number and displays a message. An invalid entry leaves the existing grades in place.

Saving writes a versioned text file. When opening a file, the program builds a separate tracker and validates the data before replacing the current one. An asterisk in the title marks unsaved changes, and closing or opening another file offers Save, Discard, or Cancel.

### Slide 6. Testing and design lessons

The project includes thirteen automated tests covering model logic, storage, and JavaFX controls. The checks cover the expected grade calculations, invalid input, course separation, study-time totals, and file round trips. The JavaFX test fires real buttons and checks the displayed results.

Separating the model from the interface makes those checks easier to run. The project also uses a recursive method to total study minutes across the course list. For further development, I would add configurable grade weights and direct editing of existing grades.

### Slide 7. Application demonstration

I’ll now switch to the application and show the main workflow. I’ll add a course, record grades, show a validation error, log study time, and save and reopen the data.

Action: End the slide show and switch to the running SoloTrack window. Keep recording.

## Application demonstration, about five minutes

### 1. Add a course

Action: Start with an empty application. Enter CSI 2300 and click Add Course.

“I’ll start by adding CSI 2300. Each course has its own assignment list and study minutes. The new course is selected automatically, and it shows No grades yet.”

### 2. Add the quiz and exam

Action: Enter Quiz 1, choose Quiz, enter earned 18 and possible 20, and click Add Assignment. Then enter Exam 1, choose Exam, enter earned 40 and possible 50, and add it.

“The quiz is ninety percent and the exam is eighty percent. The course average is now eighty-five percent. This matches the calculation I showed on the slide.”

### 3. Show invalid input

Action: Enter Bad score as the title, choose Homework, and enter earned 21 and possible 20. Click Add Assignment.

“Here I’m trying to enter more earned points than the maximum. The program shows an error. The existing assignments and average stay in place.”

Action: Change the title to Homework 1 and enter earned 10 and possible 10, then click Add Assignment.

“After correcting the score, the new assignment is one hundred percent. The mean of ninety, eighty, and one hundred is ninety percent.”

### 4. Log study time and switch courses

Action: Enter 45 in the study-minutes field and click Log Study Time. Add MTH 1554 as another course and log 30 minutes. Click CSI 2300 in the course list.

“CSI 2300 has forty-five study minutes, and the second course has thirty. The footer totals them to seventy-five minutes. Switching back to CSI shows its original grades. These course records stay separate.”

### 5. Save and reopen

Action: Click Save. Choose Documents or another practice folder and enter SoloTrack_Demo.solotrack. Save it. Click Open and select the same file.

“I’m saving the tracker to a local file. When I reopen it, the courses, assignment types, scores, and study time return. The application validates the file before replacing the current tracker.”

### 6. Remove an assignment and close

Action: Select Homework 1, click Remove Selected Assignment, and confirm.

“Removing the homework returns the course average to eighty-five percent. The title now has an asterisk to show unsaved changes.”

“That completes the main workflow. The repository includes the source, both manuals, the UML, and automated tests. A future improvement would be configurable category weights so the calculation could match different syllabuses. Thank you for watching.”

Action: Stop the recording. Play back the beginning and the Save/Open section. Make sure the recording contains your voice, the slides, and a visible working app.

## Add the recording to the submission

Rename the finished video SoloTrack_Presentation_Prakrit_Solanki.mp4, or keep the .mov extension if your recorder creates a MOV file. Upload it to the final Moodle submission if file uploads are allowed. If the video exceeds the Moodle limit, upload it to a shareable location permitted by your professor, verify viewing access, and include its link in the final submission and repository README. An unlisted YouTube video is one option mentioned in the assignment. Keep classmates’ recordings and grading sheets private.

## Peer grading

Use the original spreadsheet supplied by your professor. Watch the classmates’ Moodle recordings and fill the five 0–5 scoring columns according to the rubric. Add comments based on what you watched, and follow the instructor’s rules about which classmates to grade. Leave your own project ungraded. Submit the completed sheet directly to Moodle. The supplied copy has no invented scores.

## Final handoff

Submit the repository URL, the slides, and your recording or an accessible recording link. Include the completed peer sheet if possible, as requested by Prof. Yeddula. The repository already contains the source, README, user manual, implementation manual, and UML.
