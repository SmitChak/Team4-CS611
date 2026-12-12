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

        String createCourses =
            "CREATE TABLE IF NOT EXISTS Courses (" +
            "course_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "course_num TEXT NOT NULL, " +
            "start_date TEXT NOT NULL, " +
            "end_date TEXT NOT NULL, " +
            "notes TEXT)";

        String createStudents =
            "CREATE TABLE IF NOT EXISTS Students (" +
            "student_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "u_number TEXT NOT NULL UNIQUE, " +
            "first_name TEXT NOT NULL, " +
            "last_name TEXT NOT NULL, " +
            "email TEXT NOT NULL)";
        
        String createEnrollments =
            "CREATE TABLE IF NOT EXISTS Enrollments (" +
            "enrollment_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "course_id INTEGER NOT NULL, " +
            "student_id INTEGER NOT NULL, " +
            "notes TEXT, " +
            "FOREIGN KEY (course_id) REFERENCES Courses(course_id), " +
            "FOREIGN KEY (student_id) REFERENCES Students(student_id), " +
            "UNIQUE(course_id, student_id))";

        String createAssignments =
            "CREATE TABLE IF NOT EXISTS Assignments (" +
            "assignment_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "assignment_name TEXT NOT NULL, " +
            "course_id INTEGER NOT NULL, " +
            "max_points REAL NOT NULL CHECK(max_points > 0), " +
            "type TEXT NOT NULL, " +
            "FOREIGN KEY (course_id) REFERENCES Courses(course_id), " +
            "UNIQUE(course_id, assignment_name))";

        String createGrades =
            "CREATE TABLE IF NOT EXISTS Grades (" +
            "grade_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "student_id INTEGER NOT NULL, " +
            "assignment_id INTEGER NOT NULL, " +
            "earned_points REAL NOT NULL CHECK(earned_points >= 0), " +
            "FOREIGN KEY (student_id) REFERENCES Students(student_id), " +
            "FOREIGN KEY (assignment_id) REFERENCES Assignments(assignment_id), " +
            "UNIQUE(student_id, assignment_id))";
        
        String createGradebookWeights = 
            "CREATE TABLE IF NOT EXISTS GradebookWeights (" +
            "weight_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "course_id INTEGER NOT NULL, " +
            "assignment_type TEXT NOT NULL," +
            "weight REAL NOT NULL CHECK(weight >= 0 AND weight <= 100)," +
            "FOREIGN KEY (course_id) REFERENCES Courses(course_id)," +
            "UNIQUE(course_id, assignment_type))";

        // One grade scale per course. Each column is the minimum percentage for that letter.
        // F is always 0, so it isn't stored. The CHECK keeps the letters in order between 0 and 100.
        String createFinalGradeScales =
            "CREATE TABLE IF NOT EXISTS FinalGradeScales (" +
            "final_grade_scale_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "course_id INTEGER NOT NULL UNIQUE, " +
            "a REAL NOT NULL, " +
            "a_minus REAL NOT NULL, " +
            "b_plus REAL NOT NULL, " +
            "b REAL NOT NULL, " +
            "b_minus REAL NOT NULL, " +
            "c_plus REAL NOT NULL, " +
            "c REAL NOT NULL, " +
            "c_minus REAL NOT NULL, " +
            "d_plus REAL NOT NULL, " +
            "d REAL NOT NULL, " +
            "d_minus REAL NOT NULL, " +
            "FOREIGN KEY (course_id) REFERENCES Courses(course_id), " +
            "CHECK(100 >= a AND a > a_minus AND a_minus > b_plus AND b_plus > b " +
            "AND b > b_minus AND b_minus > c_plus AND c_plus > c AND c > c_minus " +
            "AND c_minus > d_plus AND d_plus > d AND d > d_minus AND d_minus > 0))";

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(createCourses);
            statement.execute(createGradebookWeights);
            statement.execute(createStudents);
            statement.execute(createEnrollments);
            statement.execute(createAssignments);
            statement.execute(createGrades);
            statement.execute(createFinalGradeScales);

            System.out.println("Database tables are ready.");

        } catch (SQLException e) {
            System.out.println("Database initialization failed:");
            e.printStackTrace();
        }
    }
}