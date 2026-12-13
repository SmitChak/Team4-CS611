import db.DatabaseManager;
import models.Course;
import java.util.List;
import java.time.LocalDate;
import db.DatabaseInitializer;

public class DatabaseTest {

    static void testCreateCourse() {

        Course course = new Course(
                "Test Course",
                "CS 999",
                LocalDate.now().minusDays(1),
                LocalDate.now().plusMonths(3),
            "Notest");

        course.setNotes("Testing course creation");

        int courseId = DatabaseManager.saveCourse(course);

        System.out.println("Created Course ID: " + courseId);

        if (courseId <= 0) {
            System.out.println("TEST FAILED: Course creation");
            return;
        }

        Course savedCourse = DatabaseManager.getCourse(course);

        if (savedCourse != null &&
                course.getName().equals(savedCourse.getName()) &&
                course.getCourseNum().equals(savedCourse.getCourseNum()) &&
                course.getStartDate().equals(savedCourse.getStartDate()) &&
                course.getEndDate().equals(savedCourse.getEndDate()) &&
                course.getNotes().equals(savedCourse.getNotes())) {

            System.out.println("TEST PASSED: Course creation and retrieval");

        } else {
            System.out.println("TEST FAILED: Course retrieval");
        }
    }

    static void testInvalidCourse() {

        Course course = new Course(
                "Invalid Course",
                "CS 998",
                LocalDate.now(),
                LocalDate.now().minusDays(10),
            "Notes");

        int courseId = DatabaseManager.saveCourse(course);

        if (courseId == -1) {
            System.out.println("TEST PASSED: Invalid course rejected");
        } else {
            System.out.println("TEST FAILED: Invalid course accepted");
        }
    }

    public static void main(String[] args) {

        // List<Course> courses = DatabaseManager.getCurrentCourses();

        // System.out.println("Current Courses: " + courses.size());

        // for (Course course : courses) {

        // System.out.println("Course ID: " + course.getCourseId());
        // System.out.println("Course Name: " + course.getName());
        // System.out.println("Course Code: " + course.getCourseNum());
        // System.out.println("Start Date: " + course.getStartDate());
        // System.out.println("End Date: " + course.getEndDate());

        // System.out.println("Students: " +
        // DatabaseManager.getAllStudents(course).size());

        // System.out.println("Assignments: " +
        // DatabaseManager.getAllAssignments(course).size());
        // }
        DatabaseInitializer.initialize();
        testCreateCourse();
        testInvalidCourse();
    }
}