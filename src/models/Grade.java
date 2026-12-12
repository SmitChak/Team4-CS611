package models;

/**
 * Represents a relationship between a student and their assignment grade.
 */
public class Grade {
    private int gradeId;
    private Student student;
    private Assignment assignment;
    private double earnedPoints;

    // Create a new grade.
    public Grade(Student student, Assignment assignment, double earnedPoints) {
        this.student = student;
        this.assignment = assignment;
        this.earnedPoints = earnedPoints;
    }

    // Loading an existing grade.
    public Grade(int gradeId, Student student, Assignment assignment, double earnedPoints) {
        this.gradeId = gradeId;
        this.student = student;
        this.assignment = assignment;
        this.earnedPoints = earnedPoints;
    }

    public Student getStudent() {
        return student;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public double getEarnedPoints() {
        return earnedPoints;
    }

    public void setGradeId(int gradeId) {
        this.gradeId = gradeId;
    }

    public boolean setEarnedPoints(double earnedPoints) {
        if (!Double.isFinite(earnedPoints) || earnedPoints < 0) {
            return false;
        }

        this.earnedPoints = earnedPoints;
        return true;
    }

    public double getPercentage() {
        return (earnedPoints / assignment.getMaxPoints()) * 100;
    }
}
