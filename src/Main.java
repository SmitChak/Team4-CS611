import java.io.File;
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
        System.out.println("Attempting database initialization...");

        //File databaseFile = new File("data/grading.db");

        // if (!databaseFile.exists()) {
        //     System.out.println("Database not found. Initializing...");
        //     DatabaseInitializer.initialize();
        // } else {
        //     System.out.println("Database already exists. Skipping initialization.");
        // }

        // System.out.println("Complete.");

        DatabaseInitializer.initialize();

        new LoginFrame();

        // TESTING ONLY: TODO: DELETE Course should be created through frontend!!!
        // Course course = new Course("OO", "611", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 17));
        // int id = DatabaseManager.saveCourse(course);
        // course.setCourseId(id);
        // FileLoader.readCSV("data/sample_grades.csv", course);
    }    
}
