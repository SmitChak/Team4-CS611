package db;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

/**
 * Initialize the database.
 * [Safe to run on every startup: tables that already exist are left alone.]
 */
public class DatabaseInitializer {

    public static void initialize() {

        // String createCourses =
        //     "CREATE TABLE IF NOT EXISTS Courses (" +
        //     "course_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
        //     "course_name TEXT NOT NULL, " +
        //     "semester TEXT NOT NULL)";

        String createStudents =
            "CREATE TABLE IF NOT EXISTS Students (" +
            "u_number TEXT PRIMARY KEY, " +
            "first_name TEXT NOT NULL, " +
            "last_name TEXT NOT NULL, " +
            "email TEXT NOT NULL, " +
            "notes TEXT)";

        String createAssignments =
            "CREATE TABLE IF NOT EXISTS Assignments (" +
            "assignment_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "assignment_name TEXT NOT NULL UNIQUE, " +
            "max_points REAL NOT NULL CHECK(max_points > 0), " +
            "type TEXT NOT NULL) ";

        String createGrades =
            "CREATE TABLE IF NOT EXISTS Grades (" +
            "grade_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "u_number TEXT NOT NULL, " +
            "assignment_name TEXT NOT NULL, " +
            "earned_points REAL NOT NULL CHECK(earned_points >= 0), " +
            "FOREIGN KEY (u_number) REFERENCES Students(u_number), " +
            "FOREIGN KEY (assignment_name) REFERENCES Assignments(assignment_name), " +
            "UNIQUE(u_number, assignment_name))";

        // One row per letter grade: the minimum percentage for that letter.
        // One shared scale for now; add a course_id column once Courses exist.
        String createGradeThresholds =
            "CREATE TABLE IF NOT EXISTS GradeThresholds (" +
            "letter TEXT PRIMARY KEY, " +
            "min_percent REAL NOT NULL CHECK(min_percent >= 0 AND min_percent <= 100))";

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            // statement.execute(createCourses);
            statement.execute(createStudents);
            statement.execute(createAssignments);
            statement.execute(createGrades);
            statement.execute(createGradeThresholds);

            System.out.println("Database tables are ready.");

        } catch (SQLException e) {
            System.out.println("Database initialization failed:");
            e.printStackTrace();
        }
    }
}