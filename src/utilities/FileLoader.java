package utilities;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

import models.*;
import db.*;

/**
 * Loading data from a csv.
 */
public class FileLoader {
    
    private static Map<String, Student> students = new LinkedHashMap<>();
    private static Map<String, Assignment> assignments = new LinkedHashMap<>();

    /**
     * Read data from csv.
     */
    public static void readCSV(String file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int rowNumber = 1;

            reader.readLine();

            while((line = reader.readLine()) != null) {
                String data[] = line.split(",", -1);
                
                rowNumber++;
                if (data.length != 6) {
                    System.out.println("Row " + rowNumber + ": Expected 6 columns, found " + data.length);
                    continue;
                }

                String firstName = data[0].trim();
                String lastName = data[1].trim();
                String uNumber = data[2].trim();
                String email = data[3].trim();
                String assignmentName = data[4].trim();
                String gradeData = data[5].trim();

                if (firstName.isEmpty() || lastName.isEmpty() || uNumber.isEmpty() || email.isEmpty() || assignmentName.isEmpty() || gradeData.isEmpty()) {
                    System.out.println("Row " + rowNumber + ": One or more required fields are missing.");
                    continue;
                }

                // gradeDate: "45.0/60.0"
                String[] points = gradeData.split("/");
                double earnedPoints = Double.parseDouble(points[0].trim());
                double maxPoints = Double.parseDouble(points[1].trim());
                
                if (points.length != 2 || points[0].trim().isEmpty() || points[1].trim().isEmpty()) {
                    System.out.println("Row " + rowNumber + ": Invalid grade format. Expected earned/max.");
                }

                Student student = students.get(uNumber);
                if (student == null) {
                    student = new Student(firstName, lastName, uNumber, email);
                    DatabaseManager.saveStudent(student);
                    students.put(uNumber, student);
                }

                Assignment assignment = assignments.get(assignmentName);
                if (assignment == null) {
                    assignment = new Assignment(assignmentName, maxPoints);
                    DatabaseManager.saveAssignment(assignment);
                    assignments.put(assignmentName, assignment);
                }

                Grade grade = new Grade(student, assignment, earnedPoints);
                DatabaseManager.saveGrade(grade);
            }
        }
        catch (IOException | NumberFormatException e) {
            System.out.println("Error importing CSV: " + e.getMessage());
        }
    }
}
