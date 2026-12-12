package models;
import java.time.LocalDate;

/**
 * Represents a course object.
*/
public class Course {
    private int courseId;
    private String name;
    private String courseNum;
    private LocalDate startDate;
    private LocalDate endDate;
    private String notes = "";
    private GradebookWeight gradebookWeight;

    // Creating a new course
    public Course(String name, String courseNum, LocalDate startDate, LocalDate endDate, String notes) {
        this.name = name;
        this.courseNum = courseNum;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
        this.gradebookWeight = new GradebookWeight();
    }

    // Loading an existing course from database
    public Course(int courseId, String name, String courseNum, LocalDate startDate, LocalDate endDate, String notes, GradebookWeight gradebookWeight) {
        this.courseId = courseId;
        this.name = name;
        this.courseNum = courseNum;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
        this.gradebookWeight = gradebookWeight;
    }

    // Getters
    public int getCourseId() {
        return courseId;
    }

    public String getName() {
        return name;
    }

    public String getCourseNum() {
        return courseNum;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getNotes() {
        return notes;
    }

    public GradebookWeight getGradebookWeight() {
        return gradebookWeight;
    }

    // Setters
    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public void setCourseName(String name) {
        this.name = name;
    }

    public void setCourseNum(String courseNum) {
        this.courseNum = courseNum;
    }

    public void setStartDate(LocalDate date) {
        this.startDate = date;
    }

    public void setEnddate(LocalDate date) {
        this.endDate = date;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setGradebookWeight(GradebookWeight gradebookWeight) {
        this.gradebookWeight = gradebookWeight;
    }
}