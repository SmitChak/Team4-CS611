package models;

/**
 * Represents a student in a course.
 */
public class Student {
    private int studentId;
    private String firstName;
    private String lastName;
    private String uNumber;
    private String email;

    // Create a new student.
    public Student(String firstName, String lastname, String uNumber, String email) {
        this.firstName = firstName;
        this.lastName = lastname;
        this.uNumber = uNumber;
        this.email = email;
    }

    // Loading a student.
    public Student(int studentId, String firstName, String lastname, String uNumber, String email) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastname;
        this.uNumber = uNumber;
        this.email = email;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getuNumber() {
        return uNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }
}
