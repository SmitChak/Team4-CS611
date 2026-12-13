package utilities;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

import models.*;
import db.*;

/**
 * Loading data from a csv.
 */
public class FileLoader {

    /**
     * Grab students currently enrolled in course, prior to new spreadsheet upload.
     * @param course            The course object.
     * @return                  Map<String, Student> of all student objects in course.
     */
    private static Map<String, Student> getStudentsInCourse(Course course, Set<String> enrolledStudents) {
        List<Student> studentList = DatabaseManager.getAllStudents(course);
        Map<String, Student> students = new HashMap<>();
        for (Student student : studentList) {
            students.put(student.getuNumber(), student);
            enrolledStudents.add(student.getuNumber());
        }
        return students;
    }

    /**
     * Export final grades into a csv.
     * @param course            The course files to be exported.
     * @return                  1 if successfully exported, else -1.
     */
    public static int exportFinalGrades(Course course) {
        List<Student> students = DatabaseManager.getAllStudents(course);
        FinalGradeScale gradeScale = DatabaseManager.getGradeScale(course);

        // Create a new directory for all export files if not already created.
        File directory = new File("output");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String filePath = "output/" + course.getName() + ".csv";
        try (PrintWriter writer = new PrintWriter(
            new FileWriter(filePath))) {
                writer.println("firstName,lastName,UNumber,email,finalGrade,letterGrade");
                for (Student student : students) {
                    double avg = GradeCalculator.getAverage(course, student);
                    String letterGrade = gradeScale.getLetterGrade(avg);

                    writer.println(
                        student.getFirstName() + "," +
                        student.getLastName()  + "," +
                        student.getuNumber() + "," +
                        student.getEmail()  + "," +
                        avg  + "," +
                        letterGrade
                    );
                }
                return 1;
        } catch(IOException e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Grab all assignments currently enrolled in course, prior to new spreadsheet upload.
     * @param course              The course object.
     * @return                    Map<String, Assignment> of all assignment objects in course.
     */
    private static Map<String, Assignment> getAssignmentsInCourse(Course course) {
        List<Assignment> assignmentList = DatabaseManager.getAllAssignments(course);
        Map<String, Assignment> assignments = new HashMap<>();
        for (Assignment assignment : assignmentList) {
            assignments.put(assignment.getAssignmentName(), assignment);
        }
        return assignments;
    }

    public static void readCSV(String file, Course course) {
        Set<String> enrolledStudents = new HashSet<>();
        Map<String, Student> students = getStudentsInCourse(course, enrolledStudents);
        Map<String, Assignment> assignments = getAssignmentsInCourse(course);

        if (course == null || course.getCourseId() <= 0) {
            System.out.println("Import failed: Invalid course.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int rowNumber = 1;

            reader.readLine();

            while((line = reader.readLine()) != null) {
                String data[] = line.split(",", -1);
                
                rowNumber++;
                // 4 = only upload students, 6 - students, grades
                if (data.length != 4 && data.length != 6) {
                    System.out.println("Row " + rowNumber + ": Expected 6 columns, found " + data.length);
                    continue;
                }

                String firstName = data[0].trim();
                String lastName = data[1].trim();
                String uNumber = data[2].trim();
                String email = data[3].trim();

                if (firstName.isEmpty() || lastName.isEmpty() || uNumber.isEmpty() || email.isEmpty()) {
                    System.out.println("Row " + rowNumber + ": One or more required fields are missing.");
                    continue;
                }

                Student student = students.get(uNumber);
                if (student == null) {
                    student = new Student(firstName, lastName, uNumber, email);
                    int studentId = DatabaseManager.saveStudent(student);

                    if (studentId <= 0) {
                        System.out.println("Row " + rowNumber + ": Could not save student.");
                        continue;
                    }
                    student.setStudentId(studentId);
                    students.put(uNumber, student);
                }

                if (!enrolledStudents.contains(uNumber)) {
                    Enrollment enrollment = new Enrollment(course, student);
                    int enrollmentId = DatabaseManager.saveEnrollment(enrollment);

                    if (enrollmentId <= 0) {
                        System.out.println("Row " + rowNumber + ": Could not enroll student.");
                        continue;
                    }

                    enrollment.setEnrollmentId(enrollmentId);
                    enrolledStudents.add(uNumber);
                }

                // To account for if only student roster is uploaded. (No grades.)
                if (data.length == 4) {
                    continue;
                }

                String assignmentName = data[4].trim();
                String gradeData = data[5].trim();

                if (assignmentName.isEmpty() || gradeData.isEmpty()) {
                    System.out.println("Row " + rowNumber + ": One or more required fields are missing.");
                    continue;
                }

                // gradeDate: "45.0/60.0"
                String[] points = gradeData.split("/", -1);

                if (points.length != 2 || points[0].trim().isEmpty() || points[1].trim().isEmpty()) {
                    System.out.println("Row " + rowNumber + ": Invalid grade format.");
                    continue;
                }

                double earnedPoints = Double.parseDouble(points[0].trim());
                double maxPoints = Double.parseDouble(points[1].trim());

                if (earnedPoints < 0 || maxPoints <= 0) {
                    System.out.println("Row " + rowNumber + ": Invalid grade values.");
                    continue;
                }


                Assignment assignment = assignments.get(assignmentName);
                if (assignment == null) {
                    assignment = new Assignment(assignmentName, course, maxPoints);
                    int assigmentId = DatabaseManager.saveAssignment(assignment);
                    if (assigmentId <= 0) {
                        System.out.println("Row " + rowNumber + ": Could not save assignment.");
                        continue;
                    }
                    assignment.setAssignmentId(assigmentId);
                    assignments.put(assignmentName, assignment);
                }

                Grade grade = new Grade(student, assignment, earnedPoints);
                int gradeId = DatabaseManager.saveGrade(grade);
                if (gradeId <= 0) {
                    System.out.println("Row " + rowNumber + ": Could not save grade.");
                    continue;
                }
                grade.setGradeId(gradeId);
            }
        }
        catch (IOException | NumberFormatException e) {
            System.out.println("Error importing CSV: " + e.getMessage());
        }
    }
}
