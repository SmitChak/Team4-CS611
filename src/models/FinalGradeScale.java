package models;

import java.util.*;

/**
 * Represents the letter grade scale for a course.
 * Converts a final percentage into a letter grade using
 * minimum percentages that the professor can change.
 */
public class FinalGradeScale {
    private int finalGradeScaleId;
    private int courseId;

    // Letter grade -> minimum percentage, from the highest letter to the lowest
    private Map<String, Double> thresholds = new LinkedHashMap<>();

    // Create a new grade scale for a course.
    // Starts as the standard scale: A 93+, A- 90-92, B+ 87-89, ... F below 60
    public FinalGradeScale(int courseId) {
        this.courseId = courseId;
        thresholds.put("A", 93.0);
        thresholds.put("A-", 90.0);
        thresholds.put("B+", 87.0);
        thresholds.put("B", 83.0);
        thresholds.put("B-", 80.0);
        thresholds.put("C+", 77.0);
        thresholds.put("C", 73.0);
        thresholds.put("C-", 70.0);
        thresholds.put("D+", 67.0);
        thresholds.put("D", 63.0);
        thresholds.put("D-", 60.0);
        thresholds.put("F", 0.0);
    }

    // Loading a saved grade scale.
    public FinalGradeScale(int finalGradeScaleId, int courseId, Map<String, Double> savedThresholds) {
        this(courseId);
        this.finalGradeScaleId = finalGradeScaleId;
        for (String letter : thresholds.keySet()) {
            if (savedThresholds.containsKey(letter)) {
                thresholds.put(letter, savedThresholds.get(letter));
            }
        }
    }

    public int getFinalGradeScaleId() {
        return finalGradeScaleId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setFinalGradeScaleId(int finalGradeScaleId) {
        this.finalGradeScaleId = finalGradeScaleId;
    }

    // Read-only, so thresholds can only be changed through setThreshold()
    public Map<String, Double> getThresholds() {
        return Collections.unmodifiableMap(thresholds);
    }

    // Changes the minimum percentage for a letter grade.
    // Returns false and leaves the scale unchanged if the new value is not allowed.
    public boolean setThreshold(String letter, double minPercent) {
        List<String> letters = new ArrayList<>(thresholds.keySet());
        int index = letters.indexOf(letter);

        if (index == -1) {
            System.out.println("Unknown letter grade: " + letter);
            return false;
        }

        if (index == letters.size() - 1) {
            System.out.println(letter + " must stay at 0 so every grade gets a letter.");
            return false;
        }

        if (Double.isNaN(minPercent) || minPercent < 0 || minPercent > 100) {
            System.out.println(letter + " must be between 0 and 100.");
            return false;
        }

        // Must stay below the letter above it
        if (index > 0) {
            String higher = letters.get(index - 1);
            if (minPercent >= thresholds.get(higher)) {
                System.out.println(letter + " must be lower than " + higher + " (" + thresholds.get(higher) + ").");
                return false;
            }
        }

        // Must stay above the letter below it
        String lower = letters.get(index + 1);
        if (minPercent <= thresholds.get(lower)) {
            System.out.println(letter + " must be higher than " + lower + " (" + thresholds.get(lower) + ").");
            return false;
        }

        thresholds.put(letter, minPercent);
        return true;
    }

    // Returns the letter grade for a final percentage.
    // The percentage is rounded to the nearest whole number first,
    // and totals over 100 get the top letter.
    public String getLetterGrade(double percent) {
        long rounded = Math.round(percent);

        for (Map.Entry<String, Double> entry : thresholds.entrySet()) {
            if (rounded >= entry.getValue()) {
                return entry.getKey();
            }
        }

        return "F";
    }
}
