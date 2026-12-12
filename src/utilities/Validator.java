package utilities;

import models.Assignment;
import models.Course;
import models.Enrollment;
import models.FinalGradeScale;
import models.Grade;
import models.Student;

/**
 * Utility class with functions to validate data input.
 */
public class Validator {
    
    public static boolean isValidCourse(Course course) {
        if (course == null) return false;

        if (course.getCourseId() < 0) return false;

        if (course.getName() == null || course.getName().trim().isEmpty()) return false;

        if (course.getCourseNum() == null || course.getCourseNum().trim().isEmpty()) return false;

        if (course.getStartDate() == null || course.getEndDate() == null) return false;

        if (course.getEndDate().isBefore(course.getStartDate())) return false;

        return true;
    }


    public static boolean isValidAssignment(Assignment assignment) {

        if (assignment == null) return false;

        if (assignment.getAssignmentName() == null || assignment.getAssignmentName().trim().isEmpty()) {
            return false;
        }

        if (assignment.getCourse() == null || assignment.getCourse().getCourseId() <= 0) {
            return false;
        }

        if (assignment.getMaxPoints() <= 0 || !Double.isFinite(assignment.getMaxPoints())) return false;

        if (assignment.getAssignmentType() == null) return false;

        return true;
    }

    public static boolean isValidGrade(Grade grade) {
        if (grade == null ||
            grade.getStudent() == null ||
            grade.getAssignment() == null ||
            grade.getStudent().getStudentId() <= 0 ||
            grade.getAssignment().getAssignmentId() <= 0) {
            return false;
        }

        if (!Double.isFinite(grade.getEarnedPoints()) ||
            grade.getEarnedPoints() < 0) {
            return false;
        }

        return true;
    }

    public static boolean isValidStudent(Student student) {
        if (student == null) return false;

        if (student.getFirstName() == null ||
            student.getFirstName().trim().isEmpty()) {
            return false;
        }

        if (student.getLastName() == null ||
            student.getLastName().trim().isEmpty()) {
            return false;
        }

        if (student.getuNumber() == null ||
            student.getuNumber().trim().isEmpty()) {
            return false;
        }

        return true;
    }

    public static boolean isValidEnrollment(Enrollment enrollment) {
        if (enrollment == null) return false;

        if (enrollment.getCourse() == null ||
            enrollment.getStudent() == null) {
            return false;
        }

        if (enrollment.getCourse().getCourseId() <= 0 ||
            enrollment.getStudent().getStudentId() <= 0) {
            return false;
        }

        return true;
    }

    public static boolean isValidFinalGradeScale(FinalGradeScale scale) {
        if (scale == null) return false;

        if (scale.getCourseId() <= 0) return false;

        return true;
    }
}
