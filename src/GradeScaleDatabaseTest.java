import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import db.DatabaseInitializer;
import db.DatabaseManager;
import models.AssignmentType;
import models.Course;
import models.FinalGradeScale;
import models.GradebookWeight;

/**
 * Used to test saving and loading grade scales and gradebook weights.
 * Run it from the project folder, like Main.
 * It runs on an empty test database and puts data/grading.db back when it's done.
 */
public class GradeScaleDatabaseTest {
    private static int failures = 0;

    public static void main(String[] args) throws IOException {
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
            runChecks();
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
    }

    static void runChecks() {
        Course course1 = createCourse("Test Course 1", "CS 001");
        Course course2 = createCourse("Test Course 2", "CS 002");

        // A course with nothing saved gets the standard scale
        FinalGradeScale unsaved = DatabaseManager.getGradeScale(course1);
        check("course with nothing saved gets the standard scale (A- = 90)",
                unsaved.getThresholds().get("A-") == 90.0);
        check("that scale has no id yet but knows its course",
                unsaved.getFinalGradeScaleId() == 0 && unsaved.getCourseId() == course1.getCourseId());

        // Save and load a changed scale
        FinalGradeScale scale1 = new FinalGradeScale(course1.getCourseId());
        scale1.setThreshold("A-", 92);
        int id1 = DatabaseManager.saveGradeScale(scale1);
        check("save returns an id and sets it on the scale", id1 > 0 && scale1.getFinalGradeScaleId() == id1);

        FinalGradeScale loaded1 = DatabaseManager.getGradeScale(course1);
        check("saved scale loads back with A- = 92", loaded1.getThresholds().get("A-") == 92.0);
        check("loaded scale has the same id and course",
                loaded1.getFinalGradeScaleId() == id1 && loaded1.getCourseId() == course1.getCourseId());
        check("all 12 letters load back in order",
                String.join(",", loaded1.getThresholds().keySet()).equals("A,A-,B+,B,B-,C+,C,C-,D+,D,D-,F"));

        // A second course keeps its own scale
        int id2 = DatabaseManager.saveGradeScale(new FinalGradeScale(course2.getCourseId()));
        check("second course gets its own id", id2 > 0 && id2 != id1);
        check("second course still has the standard scale",
                DatabaseManager.getGradeScale(course2).getThresholds().get("A-") == 90.0);

        // Saving again updates the same row
        loaded1.setThreshold("B", 84);
        check("saving again keeps the same id", DatabaseManager.saveGradeScale(loaded1) == id1);
        check("the change loads back (B = 84)", DatabaseManager.getGradeScale(course1).getThresholds().get("B") == 84.0);

        // Bad data is refused
        System.out.println("(The error messages below are expected: they come from the checks that bad data is refused.)");
        Map<String, Double> outOfOrder = new HashMap<>(loaded1.getThresholds());
        outOfOrder.put("B", 95.0);
        check("scale with B above B+ is refused",
                DatabaseManager.saveGradeScale(new FinalGradeScale(id1, course1.getCourseId(), outOfOrder)) == -1);
        check("refused save leaves the old scale (B = 84)",
                DatabaseManager.getGradeScale(course1).getThresholds().get("B") == 84.0);
        check("scale for a course that doesn't exist is refused",
                DatabaseManager.saveGradeScale(new FinalGradeScale(999999)) == -1);
        check("scale with no course is refused", DatabaseManager.saveGradeScale(new FinalGradeScale(0)) == -1);
        check("null scale is refused", DatabaseManager.saveGradeScale(null) == -1);
        check("null course gives null", DatabaseManager.getGradeScale(null) == null);

        // Gradebook weights save and load back
        GradebookWeight weights = new GradebookWeight();
        weights.setWeightType(AssignmentType.INDEPENDENT_ASSIGNMENTS, 20);
        weights.setWeightType(AssignmentType.MIDTERM, 50);
        weights.setWeightType(AssignmentType.FINAL, 30);
        weights.setWeightType(AssignmentType.UNASSIGNED, 0);
        course1.setGradebookWeight(weights);
        check("weights save", DatabaseManager.saveGradebookWeights(course1) > 0);

        GradebookWeight loadedWeights = DatabaseManager.getCourse(course1).getGradebookWeight();
        check("weights load back as 20/50/30/0",
                loadedWeights.getWeight(AssignmentType.INDEPENDENT_ASSIGNMENTS) == 20.0
                && loadedWeights.getWeight(AssignmentType.MIDTERM) == 50.0
                && loadedWeights.getWeight(AssignmentType.FINAL) == 30.0
                && loadedWeights.getWeight(AssignmentType.UNASSIGNED) == 0.0);
    }

    // Saves a test course and returns it with its id set
    static Course createCourse(String name, String courseNum) {
        Course course = new Course(name, courseNum, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 17), "");
        course.setCourseId(DatabaseManager.saveCourse(course));
        return course;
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
