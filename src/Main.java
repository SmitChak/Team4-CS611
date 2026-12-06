import db.DatabaseInitializer;
import utilities.*;

/**
 * Entry point to application.
 */
public class Main {
    public static void main(String[] args) {
        // Runs on every startup so tables added later (e.g. GradeThresholds) are
        // created in existing databases too. Tables that already exist are left alone.
        System.out.println("Initializing database...");
        DatabaseInitializer.initialize();

        System.out.println("Complete.");


        FileLoader.readCSV("data/sample_grades.csv");
    }    
}
