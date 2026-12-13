package models;

/***
 * Represents an assigment in a course.
 */
public class Assignment {
    private int assignmentId;
    private String assignmentName;
    private Course course;
    private double maxPoints;
    private AssignmentType type;

    // Create a new assignment.
    public Assignment(String assignmentName, Course course, double maxPoints) {
        this.assignmentName = assignmentName;
        this.course = course;
        this.maxPoints = maxPoints;
        this.type = AssignmentType.UNASSIGNED;
    }

    // Loading an existing assignment.
    public Assignment(int assignmentId, String assignmentName, Course course, double maxPoints, AssignmentType type) {
        this.assignmentId = assignmentId;
        this.assignmentName = assignmentName;
        this.course = course;
        this.maxPoints = maxPoints;
        this.type = type;
    }

    public String getAssignmentName() {
        return assignmentName;
    }

    public double getMaxPoints() {
        return maxPoints;
    }

    public Course getCourse() {
        return course;
    }

    public AssignmentType getAssignmentType() {
        return type;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assigmentId) {
        this.assignmentId = assigmentId;
    }

    public void setAssignmentType(AssignmentType type) {
        this.type = type;
    }

    public void setAssignmentName(String assignmentName) {
        this.assignmentName = assignmentName;
    }

    public void setMaxPoints(double maxPoints) {
        this.maxPoints = maxPoints;
    }
}
