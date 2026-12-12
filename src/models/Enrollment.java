package models;

/**
 * Defining the student - course relationship.
 */
public class Enrollment {
    private int enrollmentId;
    private Course course;
    private Student student;
    private String notes;

    // Creating a new enrollment
    public Enrollment(Course course, Student student) {
        this.course = course;
        this.student = student;
        this.notes = "";
    }

    // Loading an existing enrollment from the database
    public Enrollment(int enrollmentId, Course course, Student student, String notes) {
        this.enrollmentId = enrollmentId;
        this.course = course;
        this.student = student;
        this.notes = notes;
    }

    public int getEnrollmentId() {
        return enrollmentId;
    }

    public Course getCourse() {
        return course;
    }

    public Student getStudent() {
        return student;
    }

    public String getNotes() {
        return notes;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}