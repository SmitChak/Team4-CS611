import db.DatabaseInitializer;
import gui.LoginFrame;

/**
 * Entry point to application.
 */
public class Main {
    public static void main(String[] args) {

        // Initialize the database on every startup so newly
        // introduced tables are created in existing databases.
        System.out.println("Attempting database initialization...");
        DatabaseInitializer.initialize();

        new LoginFrame();
    }
}