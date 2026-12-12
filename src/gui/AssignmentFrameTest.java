package gui;

import java.awt.Window;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

import javax.swing.JDialog;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import db.DatabaseInitializer;
import db.DatabaseManager;
import models.Assignment;
import models.AssignmentType;
import models.Course;
import models.FinalGradeScale;
import models.GradebookWeight;
import models.Student;
import utilities.FileLoader;
import utilities.GradeCalculator;

/**
 * Used to test the Assignments & Weights screens and the gradebook's Letter
 * Grade column.
 * Opens the real windows and changes them from code, as if someone were
 * clicking.
 * Run it from the project folder, like Main. It needs a desktop because it
 * opens windows.
 * It runs on an empty test database and puts data/grading.db back when it's
 * done.
 */
public class AssignmentFrameTest {
    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        Path database = Paths.get("data/grading.db");
        Path backup = Files.createTempFile("grading_backup", ".db");
        boolean hadDatabase = Files.exists(database);

        // Move the real database out of the way and start from an empty one
        if (hadDatabase) {
            Files.copy(database, backup, StandardCopyOption.REPLACE_EXISTING);
            Files.delete(database);
            System.out.println("Backed up data/grading.db to " + backup);
        }

        try {
            DatabaseInitializer.initialize();

            Course course = new Course("Test Course", "CS 001", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 17),
                    "");
            course.setCourseId(DatabaseManager.saveCourse(course));
            FileLoader.readCSV("data/sample_grades.csv", course);

            Course emptyCourse = new Course("Empty Course", "CS 002", LocalDate.of(2026, 9, 1),
                    LocalDate.of(2026, 12, 17), "");
            emptyCourse.setCourseId(DatabaseManager.saveCourse(emptyCourse));

            testAssignmentFrame(course);
            testLetterGrades(course);
            testEmptyCourse(emptyCourse);
            testWeightFrame(course);
        } finally {
            // Put the real database back
            if (hadDatabase) {
                Files.move(backup, database, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Restored data/grading.db");
            } else {
                Files.deleteIfExists(database);
                Files.deleteIfExists(backup);
            }
        }

        if (failures == 0) {
            System.out.println("All checks passed.");
        } else {
            System.out.println(failures + " check(s) failed.");
        }

        // Closes any windows that are still open
        System.exit(0);
    }

    // Assignment types and the grade scale
    static void testAssignmentFrame(Course course) throws Exception {
        AssignmentFrame frame = onScreen(() -> new AssignmentFrame(course, null));

        check("table has a row for each assignment",
                frame.assignmentTable.getRowCount() == DatabaseManager.getAllAssignments(course).size());
        check("A- covers 90 to 92", frame.rangeLabels.get("A-").getText().equals("90 to 92"));
        check("F can't be edited", !frame.minFields.get("F").isEditable());

        // Mistakes are refused and nothing is saved
        doOnScreen(() -> {
            frame.minFields.get("B").setText("95");
            frame.save();
        });
        check("B above B+ is refused with a message", frame.statusLabel.getText().equals("B must be lower than B+."));
        check("nothing was saved", DatabaseManager.getGradeScale(course).getFinalGradeScaleId() == 0);

        doOnScreen(() -> {
            frame.minFields.get("B").setText("abc");
            frame.save();
        });
        check("a non-number is refused", frame.statusLabel.getText().equals("B needs a number."));

        doOnScreen(() -> {
            frame.minFields.get("B").setText("83");
            frame.minFields.get("D-").setText("0");
            frame.save();
        });
        check("D- of 0 is refused", frame.statusLabel.getText().startsWith("D- must be above 0"));

        // A real change: A- to 91.5 and the first assignment to MIDTERM
        doOnScreen(() -> {
            frame.minFields.get("D-").setText("60");
            frame.minFields.get("A-").setText("91.5");
            frame.assignmentTable.setValueAt(AssignmentType.MIDTERM, 0, 2);
            frame.save();
        });
        check("shows Saved.", frame.statusLabel.getText().equals("Saved."));
        check("scale saved with A- = 91.5", DatabaseManager.getGradeScale(course).getThresholds().get("A-") == 91.5);
        check("A- now covers 92 to 92", frame.rangeLabels.get("A-").getText().equals("92 to 92"));
        String firstAssignment = (String) frame.assignmentTable.getValueAt(0, 0);
        check("first assignment saved as MIDTERM", typeInDatabase(course, firstAssignment) == AssignmentType.MIDTERM);

        // Reset fills in the standard scale, but only Save saves it
        doOnScreen(() -> frame.resetGradeScale());
        check("Reset fills in the standard scale", frame.minFields.get("A-").getText().equals("90"));
        check("Reset doesn't save on its own", DatabaseManager.getGradeScale(course).getThresholds().get("A-") == 91.5);
        doOnScreen(() -> frame.save());
        check("Save after Reset saves the standard scale",
                DatabaseManager.getGradeScale(course).getThresholds().get("A-") == 90.0);

        check("closing the window doesn't exit the app",
                frame.getDefaultCloseOperation() == WindowConstants.DISPOSE_ON_CLOSE);
        doOnScreen(() -> frame.dispose());
    }

    // The gradebook's Letter Grade column uses the course's saved scale
    static void testLetterGrades(Course course) throws Exception {
        // Raise A to 99, so students at 93-98 get A- instead of A
        FinalGradeScale scale = DatabaseManager.getGradeScale(course);
        scale.setThreshold("A", 99);
        DatabaseManager.saveGradeScale(scale);

        GradebookFrame frame = onScreen(() -> new GradebookFrame(course, null));
        JTable table = frame.studentTable;
        int columns = table.getColumnCount();

        check("columns end with Final Grades, Letter Grade, Notes",
                table.getColumnName(columns - 3).equals("Final Grades")
                        && table.getColumnName(columns - 2).equals("Letter Grade")
                        && table.getColumnName(columns - 1).equals("Notes"));
        check("only Notes can be edited",
                table.isCellEditable(0, columns - 1) && !table.isCellEditable(0, columns - 2));

        doOnScreen(() -> frame.calculateAvgGrades());

        List<Student> students = DatabaseManager.getAllStudents(course);
        FinalGradeScale savedScale = DatabaseManager.getGradeScale(course);
        boolean allMatch = !students.isEmpty();
        for (int i = 0; i < students.size(); i++) {
            double average = GradeCalculator.getAverage(course, students.get(i));
            String letter = (String) table.getValueAt(i, columns - 2);
            if (!savedScale.getLetterGrade(average).equals(letter)) {
                allMatch = false;
            }
        }
        check("every student's letter matches their grade on the saved scale", allMatch);

        doOnScreen(() -> {
            table.setValueAt("test note", 0, columns - 1);
            frame.fetchNotes();
        });
        check("Save Notes still reads the Notes column",
                "test note".equals(
                        frame.getStudentNote(students.get(0).getuNumber())));

        doOnScreen(() -> frame.dispose());
    }

    // A course with no assignments yet
    static void testEmptyCourse(Course emptyCourse) throws Exception {
        AssignmentFrame frame = onScreen(() -> new AssignmentFrame(emptyCourse, null));
        check("course with no assignments shows no table", frame.assignmentTable == null);
        doOnScreen(() -> frame.save());
        check("course with no assignments can still save its scale", frame.statusLabel.getText().equals("Saved."));
        doOnScreen(() -> frame.dispose());
    }

    // The Set Weights screen
    static void testWeightFrame(Course course) throws Exception {
        GradebookWeightFrame frame = onScreen(() -> new GradebookWeightFrame(course));
        check("a row for each assignment type", frame.weightTable.getRowCount() == AssignmentType.values().length);

        doOnScreen(() -> {
            setWeights(frame, "20", "50", "20", "0");
            frame.saveWeights();
        });
        check("weights adding up to 90 are refused",
                frame.statusLabel.getText().equals("The weights add up to 90%, not 100%."));
        check("window stays open after a refused save", frame.isDisplayable());

        doOnScreen(() -> {
            setWeights(frame, "120", "50", "30", "0");
            frame.saveWeights();
        });
        check("a weight over 100 is refused",
                frame.statusLabel.getText().equals("INDEPENDENT_ASSIGNMENTS must be between 0 and 100."));

        // Saving shows a "Weights saved." box that waits for OK
        closeMessageBoxSoon();
        doOnScreen(() -> {
            setWeights(frame, "20", "50", "30", "0");
            frame.saveWeights();
        });
        GradebookWeight saved = DatabaseManager.getCourse(course).getGradebookWeight();
        check("weights saved as 20/50/30/0",
                saved.getWeight(AssignmentType.INDEPENDENT_ASSIGNMENTS) == 20.0
                        && saved.getWeight(AssignmentType.MIDTERM) == 50.0
                        && saved.getWeight(AssignmentType.FINAL) == 30.0
                        && saved.getWeight(AssignmentType.UNASSIGNED) == 0.0);
        check("window closes after saving", !frame.isDisplayable());
    }

    // Types weights into the table. The rows are in AssignmentType order:
    // INDEPENDENT_ASSIGNMENTS, MIDTERM, FINAL, UNASSIGNED
    static void setWeights(GradebookWeightFrame frame, String... weights) {
        for (int i = 0; i < weights.length; i++) {
            frame.weightTable.setValueAt(weights[i], i, 1);
        }
    }

    // Looks up an assignment's type in the database
    static AssignmentType typeInDatabase(Course course, String assignmentName) {
        for (Assignment assignment : DatabaseManager.getAllAssignments(course)) {
            if (assignment.getAssignmentName().equals(assignmentName)) {
                return assignment.getAssignmentType();
            }
        }
        return null;
    }

    // Clicks away the "Weights saved." message box after a moment
    static void closeMessageBoxSoon() {
        new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }
            SwingUtilities.invokeLater(() -> {
                for (Window window : Window.getWindows()) {
                    if (window instanceof JDialog && window.isShowing()) {
                        window.dispose();
                    }
                }
            });
        }).start();
    }

    // Swing windows should only be touched on Swing's own thread.
    // These two helpers run code there and wait for it to finish.
    static <T> T onScreen(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    static void doOnScreen(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    // Prints PASS or FAIL for one check
    static void check(String name, boolean passed) {
        if (passed) {
            System.out.println("PASS: " + name);
        } else {
            System.out.println("FAIL: " + name);
            failures++;
        }
    }
}
