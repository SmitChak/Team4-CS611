package models;

/**
 * Represents a relationship between a student and their assignment grade.
 */
public class Grade {
    private Student student;
    private Assignment assignment;
    private double earnedPoints;

    public Grade(Student student, Assignment assignment, double earnedPoints) {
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

    public void setEarnedPoints(double earnedPoints) {
        this.earnedPoints = earnedPoints;
    }

    public double getPercentage() {
        return (earnedPoints / assignment.getMaxPoints()) * 100;
    }
}
