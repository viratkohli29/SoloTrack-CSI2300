# Testing and known limits

The project was built on Linux with OpenJDK 21 and Maven 3.9.9. The automated suite contains 13 JUnit tests and passed with no failures, errors, or skipped tests.

## Automated checks

- Equal-weight calculation: 18/20 and 40/50 produce an 85% average.
- Empty courses, zero scores, blank names, out-of-range scores, NaN, and infinity.
- Case-insensitive duplicate course rejection and independent course lists.
- Polymorphic type reporting for Exam, Quiz, and Homework.
- Defensive list copies and assignment/course removal.
- Positive study-time validation, overflow protection, and recursive totals.
- Saving/loading multiple courses, assignment subtypes, Unicode text, and study time.
- Empty save files, replacing an existing save, malformed records, and unsupported headers.
- Real JavaFX controls: create/select courses, reject invalid numeric input, add all three assignment types, update the average, log study time, and switch courses.
- Remove-assignment button and its confirmation dialog.
- Actual JavaFX screenshot captured by the dashboard test.

## Manual checks still needed on the presentation computer

Run the project in NetBeans on the actual Mac before class. Test the native Save/Open dialogs and a save/reopen cycle, close the app with unsaved changes, and check Zoom screen sharing. The native file dialogs and Zoom were not operated by the automated suite. The software-rendered Linux test does not prove the Mac graphics driver or local Java setup is configured correctly.

There is no grade guarantee: the live presentation, questions, peer evaluation, and instructor grading remain part of the course project.
