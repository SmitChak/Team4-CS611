import java.time.LocalDate;

import db.DatabaseInitializer;
import db.DatabaseManager;
import gui.LoginFrame;
import models.Course;
import utilities.*;


/**
 * Entry point to application.
 */
public class Main {
    public static void main(String[] args) {
        // Runs on every startup so tables added later (e.g. FinalGradeScales) are
        // created in existing databases too. Tables that already exist are left alone.
        System.out.println("Initializing database...");
        DatabaseInitializer.initialize();

        new LoginFrame();

        // TESTING ONLY: TODO: DELETE Course should be created through frontend!!!
        // Course course = new Course("OO", "611", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 17));
        // int id = DatabaseManager.saveCourse(course);
        // course.setCourseId(id);
        // FileLoader.readCSV("data/sample_grades.csv", course);
    }    
}
