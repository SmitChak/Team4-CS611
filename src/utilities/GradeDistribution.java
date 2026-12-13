package utilities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import db.DatabaseManager;
import models.Course;
import models.Student;

/**
 * The spread of final grades in a course, used by the dashboard's grade
 * distribution chart. Grades are grouped into 10-point ranges, and a bell
 * curve (normal fit) is worked out from the average and standard deviation.
 */
public class GradeDistribution {
    public static final double RANGE_WIDTH = 10.0;

    private final List<Double> grades;

    public GradeDistribution(List<Double> grades) {
        this.grades = new ArrayList<>(grades);
    }

    // Final grades of the students in a course who have at least one grade.
    // Students with no grades yet are left out, so they don't show up as 0%.
    public static GradeDistribution forCourse(Course course) {
        List<Double> grades = new ArrayList<>();
        for (Student student : DatabaseManager.getAllStudents(course)) {
            if (!DatabaseManager.getGradesForStudentInCourse(student, course).isEmpty()) {
                grades.add(GradeCalculator.getAverage(course, student));
            }
        }
        return new GradeDistribution(grades);
    }

    public List<Double> getGrades() {
        return Collections.unmodifiableList(grades);
    }

    public int getCount() {
        return grades.size();
    }

    public double getAverage() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (double grade : grades) {
            total += grade;
        }
        return total / grades.size();
    }

    // How spread out the grades are (population standard deviation).
    // 0 if there are fewer than two grades.
    public double getStandardDeviation() {
        if (grades.size() < 2) {
            return 0.0;
        }
        double average = getAverage();
        double total = 0.0;
        for (double grade : grades) {
            total += (grade - average) * (grade - average);
        }
        return Math.sqrt(total / grades.size());
    }

    public double getLowest() {
        return grades.isEmpty() ? 0.0 : Collections.min(grades);
    }

    public double getHighest() {
        return grades.isEmpty() ? 0.0 : Collections.max(grades);
    }

    // Where the chart starts: 50, or lower (in steps of 10) if a grade is below 50
    public double getRangeStart() {
        if (grades.isEmpty()) {
            return 50.0;
        }
        double start = Math.floor(getLowest() / RANGE_WIDTH) * RANGE_WIDTH;
        return Math.max(0.0, Math.min(50.0, start));
    }

    // Number of 10-point ranges from the start up to 100
    public int getRangeCount() {
        return (int) Math.round((100.0 - getRangeStart()) / RANGE_WIDTH);
    }

    // How many grades fall in each 10-point range, e.g. [50, 60), [60, 70), ...
    // The last range also includes 100 (and anything above it).
    public int[] getRangeCounts() {
        double start = getRangeStart();
        int[] counts = new int[getRangeCount()];

        for (double grade : grades) {
            int index = (int) Math.floor((grade - start) / RANGE_WIDTH);
            index = Math.max(0, Math.min(counts.length - 1, index));
            counts[index]++;
        }
        return counts;
    }

    // Height of the bell curve at a grade, in students per 10-point range,
    // so it can be drawn on the same scale as the bars.
    // 0 everywhere if the grades don't spread out (fewer than two, or all the same).
    public double getCurveHeight(double grade) {
        double spread = getStandardDeviation();
        if (spread == 0.0) {
            return 0.0;
        }
        double z = (grade - getAverage()) / spread;
        double density = Math.exp(-0.5 * z * z) / (spread * Math.sqrt(2 * Math.PI));
        return getCount() * RANGE_WIDTH * density;
    }
}
