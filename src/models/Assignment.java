package models;

/***
 * Represents an assigment in a course.
 */
public class Assignment {
    private String name;
    private double maxPoints;
    private AssignmentType type = AssignmentType.UNASSIGNED;

    public Assignment(String name, double maxPoints) {
        this.name = name;
        this.maxPoints = maxPoints;
    }

    public String getName() {
        return name;
    }

    public double getMaxPoints() {
        return maxPoints;
    }

    public AssignmentType getAssignmentType() {
        return type;
    }
}
