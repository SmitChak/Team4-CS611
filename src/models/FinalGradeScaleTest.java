package models;

/**
 * Used to manually test the final grade scale: letter grades
 * for different percentages, rounding, and changing thresholds.
 */
public class FinalGradeScaleTest {
    private static int failures = 0;

    public static void main(String[] args) {
        FinalGradeScale scale = new FinalGradeScale(1);

        // Standard scale: each cutoff and the value just below it
        checkLetter(scale, 93, "A");
        checkLetter(scale, 92, "A-");
        checkLetter(scale, 90, "A-");
        checkLetter(scale, 89, "B+");
        checkLetter(scale, 87, "B+");
        checkLetter(scale, 86, "B");
        checkLetter(scale, 83, "B");
        checkLetter(scale, 80, "B-");
        checkLetter(scale, 77, "C+");
        checkLetter(scale, 73, "C");
        checkLetter(scale, 70, "C-");
        checkLetter(scale, 67, "D+");
        checkLetter(scale, 63, "D");
        checkLetter(scale, 60, "D-");
        checkLetter(scale, 59, "F");
        checkLetter(scale, 0, "F");

        // Rounding to the nearest whole number
        checkLetter(scale, 92.5, "A");
        checkLetter(scale, 92.49, "A-");
        checkLetter(scale, 89.5, "A-");
        checkLetter(scale, 89.4, "B+");

        // Totals over 100 get the top letter
        checkLetter(scale, 100, "A");
        checkLetter(scale, 112.5, "A");

        // Changing a threshold
        checkChange(scale, "A-", 92, true);
        checkLetter(scale, 91.5, "A-");
        checkLetter(scale, 91.4, "B+");

        // Changes that should be rejected
        checkChange(scale, "A-", 95, false);  // above A
        checkChange(scale, "A-", 93, false);  // equal to A
        checkChange(scale, "B", 79, false);   // below B-
        checkChange(scale, "A", 101, false);  // over 100
        checkChange(scale, "D-", -1, false);  // below 0
        checkChange(scale, "Z", 50, false);   // unknown letter
        checkChange(scale, "F", 10, false);   // F stays at 0
        checkLetter(scale, 91.5, "A-");       // scale unchanged after rejected changes

        // Loading a saved scale
        FinalGradeScale loaded = new FinalGradeScale(5, 1, scale.getThresholds());
        checkLetter(loaded, 91.5, "A-");
        checkLetter(loaded, 91.4, "B+");
        checkValue("loaded id", loaded.getFinalGradeScaleId(), 5);
        checkValue("loaded course id", loaded.getCourseId(), 1);
        checkValue("new scale id before saving", new FinalGradeScale(1).getFinalGradeScaleId(), 0);

        if (failures == 0) {
            System.out.println("All checks passed.");
        } else {
            System.out.println(failures + " check(s) failed.");
        }
    }

    // Prints PASS or FAIL for the letter grade of one percentage
    static void checkLetter(FinalGradeScale scale, double percent, String expected) {
        String actual = scale.getLetterGrade(percent);
        if (actual.equals(expected)) {
            System.out.println("PASS: " + percent + " -> " + actual);
        } else {
            System.out.println("FAIL: " + percent + " -> " + actual + ", expected " + expected);
            failures++;
        }
    }

    // Prints PASS or FAIL for an id
    static void checkValue(String name, int actual, int expected) {
        if (actual == expected) {
            System.out.println("PASS: " + name + " = " + actual);
        } else {
            System.out.println("FAIL: " + name + " = " + actual + ", expected " + expected);
            failures++;
        }
    }

    // Prints PASS or FAIL for whether a threshold change was accepted
    static void checkChange(FinalGradeScale scale, String letter, double minPercent, boolean expected) {
        boolean actual = scale.setThreshold(letter, minPercent);
        String result = actual ? "accepted" : "rejected";
        if (actual == expected) {
            System.out.println("PASS: set " + letter + " to " + minPercent + " " + result);
        } else {
            System.out.println("FAIL: set " + letter + " to " + minPercent + " " + result);
            failures++;
        }
    }
}
