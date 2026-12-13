package utilities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Used to test the math behind the dashboard's grade distribution chart:
 * average, spread, the 10-point ranges, and the bell curve.
 * Doesn't touch the database.
 */
public class GradeDistributionTest {
    private static int failures = 0;

    public static void main(String[] args) {
        GradeDistribution grades = new GradeDistribution(Arrays.asList(72.0, 85.0, 88.0, 91.0, 94.0));

        check("count is 5", grades.getCount() == 5);
        check("average is 86", close(grades.getAverage(), 86.0));
        check("lowest 72, highest 94", grades.getLowest() == 72.0 && grades.getHighest() == 94.0);
        // Population standard deviation of 72, 85, 88, 91, 94: sqrt((196 + 1 + 4 + 25 + 64) / 5) = sqrt(58)
        check("standard deviation is sqrt(58), about 7.62", close(grades.getStandardDeviation(), Math.sqrt(58)));

        // Ranges start at 50: [50,60) [60,70) [70,80) [80,90) [90,100]
        check("chart starts at 50", grades.getRangeStart() == 50.0);
        check("5 ranges from 50 to 100", grades.getRangeCount() == 5);
        check("counts per range are 0, 0, 1, 2, 2",
                Arrays.equals(grades.getRangeCounts(), new int[] { 0, 0, 1, 2, 2 }));

        // Edges: 80 goes in [80,90), 100 and above go in the last range
        GradeDistribution edges = new GradeDistribution(Arrays.asList(80.0, 89.99, 90.0, 100.0, 105.0));
        check("80 and 89.99 in 80s; 90, 100 and 105 in the last range",
                Arrays.equals(edges.getRangeCounts(), new int[] { 0, 0, 0, 2, 3 }));

        // A grade below 50 moves the start down in steps of 10
        GradeDistribution low = new GradeDistribution(Arrays.asList(35.0, 80.0));
        check("a 35 makes the chart start at 30", low.getRangeStart() == 30.0 && low.getRangeCount() == 7);
        check("the 35 is in the first range", low.getRangeCounts()[0] == 1);
        check("a 0 makes the chart start at 0",
                new GradeDistribution(Arrays.asList(0.0, 50.0)).getRangeStart() == 0.0);

        // Bell curve: tallest at the average, the same on both sides, and on the bars' scale
        double peak = grades.getCurveHeight(86.0);
        check("curve is tallest at the average",
                peak > grades.getCurveHeight(80.0) && peak > grades.getCurveHeight(92.0));
        check("curve is the same distance either side of the average",
                close(grades.getCurveHeight(80.0), grades.getCurveHeight(92.0)));
        // Area under the curve should be about (number of students x range width)
        double area = 0;
        for (double x = 0; x <= 200; x += 0.01) {
            area += grades.getCurveHeight(x) * 0.01;
        }
        check("area under the curve matches 5 students on 10-point ranges", close(area / 10.0, 5.0, 0.01));

        // No curve when the grades don't spread out
        check("no curve for one student", new GradeDistribution(Arrays.asList(88.0)).getCurveHeight(88.0) == 0.0);
        check("no curve when everyone has the same grade",
                new GradeDistribution(Arrays.asList(75.0, 75.0, 75.0)).getCurveHeight(75.0) == 0.0);

        // No students with grades
        GradeDistribution empty = new GradeDistribution(new ArrayList<Double>());
        check("empty: count 0, average 0", empty.getCount() == 0 && empty.getAverage() == 0.0);
        check("empty: still has 5 empty ranges from 50", empty.getRangeCount() == 5
                && Arrays.equals(empty.getRangeCounts(), new int[5]));

        // The list passed in can't be changed from outside
        List<Double> original = new ArrayList<>(Arrays.asList(70.0, 80.0));
        GradeDistribution copy = new GradeDistribution(original);
        original.add(10.0);
        check("changing the original list doesn't change the distribution", copy.getCount() == 2);

        if (failures == 0) {
            System.out.println("All checks passed.");
        } else {
            System.out.println(failures + " check(s) failed.");
        }
    }

    static boolean close(double actual, double expected) {
        return close(actual, expected, 0.000001);
    }

    static boolean close(double actual, double expected, double tolerance) {
        return Math.abs(actual - expected) <= tolerance;
    }

    // Prints PASS or FAIL for one check
    static void check(String name, boolean passed) {
        if (passed) {
            System.out.println("PASS: " + name);
        } else {
            System.out.println("FAIL: " + name);
            failures++;
        }
    }
}
