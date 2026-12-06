package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.*;

/**
 * Queries for the database.
 */
public class DatabaseManager {
    
    public static boolean saveStudent(Student student) {
        String sql = 
            "INSERT INTO Students (u_number, first_name, last_name, email, notes) " +
            "VALUES (?, ?, ?, ?, ?) " +
            "ON CONFLICT(u_number) DO UPDATE SET " +
            "first_name = excluded.first_name, " +
            "last_name = excluded.last_name, " +
            "email = excluded.email, " +
            "notes = excluded.notes";
        
        return executeUpdate(sql, student.getuNumber(), student.getFirstName(), student.getLastName(), student.getEmail(), student.getNote());
    }

    public static boolean saveAssignment(Assignment assignment) {
        String sql = 
            "INSERT INTO Assignments (assignment_name, max_points, type) " +
            "VALUES (?, ?, ?) " +
            "ON CONFLICT(assignment_name) DO UPDATE SET " +
            "max_points = excluded.max_points, " +
            "type = excluded.type";
        
        return executeUpdate(sql, assignment.getName(), assignment.getMaxPoints(), assignment.getAssignmentType());
    }

    public static boolean saveGrade(Grade grade) {
        String sql =
            "INSERT INTO Grades (u_number, assignment_name, earned_points) " +
            "VALUES (?, ?, ?) " +
            "ON CONFLICT(u_number, assignment_name) DO UPDATE SET " + 
            "earned_points = excluded.earned_points";

        return executeUpdate(sql, grade.getStudent().getuNumber(), grade.getAssignment().getName(), grade.getEarnedPoints());
    }

    private static boolean executeUpdate(String sql, Object... params) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            
            PreparedStatement ps = conn.prepareStatement(sql);
            
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i+1, params[i]);
            }

            ps.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Error saving " + e.getMessage());
            return false;
        }
        return true;
    }
}
