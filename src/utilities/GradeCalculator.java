package utilities;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import models.*;
import db.DatabaseManager;

/**
 * Calculates the final grade of a student.
 */
public class GradeCalculator {

    /**
     * [Used on frontend] Calculate the average grade of a student for a course.
     * @param course                The course to be calculated in.
     * @param student               The student in the course.
     * @return                      The student's grade.
     */
    public static double getAverage(Course course, Student student) {
        List<Assignment> assignments = DatabaseManager.getAllAssignments(course);
        List<Grade> grades = DatabaseManager.getGradesForStudentInCourse(student, course);
        GradebookWeight gradebookWeight = course.getGradebookWeight();

        return calculate(assignments, grades, gradebookWeight);
    }


    /**
     * Calculate the class average.
     * @param course                The course object.
     * @return                      The class average.
     */
    public static double getClassAverage(Course course) {
        List<Student> students = DatabaseManager.getAllStudents(course);
        if (students.isEmpty()) return 0.0;

        double totalGrade = 0.0;
        for (Student student: students) {
            double studentAverage = getAverage(course, student);
            totalGrade += studentAverage;
        }
        
        return Math.round((totalGrade / students.size()) * 100.0) / 100.0;
    }

    /**
     * The mathemtical portion to calculate a student's current average.
     * @param assignments                   List of assignments inputed in course.
     * @param grades                        The student's grades for each assignment.
     * @param gradebookWeight               The weights of each assignment type.
     * @return                              The calculated grade.
     */
    private static double calculate(List<Assignment> assignments, List<Grade> grades, GradebookWeight gradebookWeight) {
        Map<AssignmentType, Double> earnedPoints = new HashMap<>();
        Map<AssignmentType, Double> possiblePoints = new HashMap<>();

        // Initialize category totals
        for (AssignmentType type : gradebookWeight.getWeights().keySet()) {
            earnedPoints.put(type, 0.0);
            possiblePoints.put(type, 0.0);
        }

        // Match each grade to its assignment
        for (Grade grade : grades) {
            for (Assignment assignment : assignments) {
                if (grade.getAssignment().getAssignmentId() == assignment.getAssignmentId()) {
                    AssignmentType type = assignment.getAssignmentType();

                    earnedPoints.put(type, earnedPoints.get(type) + grade.getEarnedPoints());
                    possiblePoints.put(type, possiblePoints.get(type) + assignment.getMaxPoints());
                    break;
                }
            }
        }

        double finalGrade = 0.0;
        for (AssignmentType type : earnedPoints.keySet()) {
            double earned = earnedPoints.get(type);
            double possible = possiblePoints.get(type);

            if (possible == 0) {
                continue;
            }

            // Cannot go over max total points.
            if (earned > possible) {
                earned = possible;
            }

            double categoryAverage = (earned / possible) * 100.0;
            double categoryWeight = gradebookWeight.getWeight(type);

            finalGrade += categoryAverage * (categoryWeight / 100.0);
        }

        // Round to two decimal places
        return Math.round(finalGrade * 100.0) / 100.0;
    }
}
