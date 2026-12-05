import java.io.File;

import db.DatabaseInitializer;
import utilities.*;

/**
 * Entry point to application.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("Attempting database initialization...");

        File databaseFile = new File("data/grading.db");

        if (!databaseFile.exists()) {
            System.out.println("Database not found. Initializing...");
            DatabaseInitializer.initialize();
        } else {
            System.out.println("Database already exists. Skipping initialization.");
        }

        System.out.println("Complete.");


        FileLoader.readCSV("data/sample_grades.csv");
    }    
}
