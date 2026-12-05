package models;

/**
 * Represents a student in a course.
 */
public class Student {
    private String firstName;
    private String lastName;
    private String uNumber;
    private String email;
    private String note = "";

    public Student(String firstName, String lastname, String uNumber, String email) {
        this.firstName = firstName;
        this.lastName = lastname;
        this.uNumber = uNumber;
        this.email = email;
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

    public String getNote() {
        return note;
    }
}
