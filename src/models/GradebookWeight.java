package models;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks the weights for all assignment types.
 */
public class GradebookWeight {
    private Map<AssignmentType, Double> weights;

    public GradebookWeight() {
        weights = new HashMap<>();
        weights.put(AssignmentType.INDEPENDENT_ASSIGNMENTS, 0.0);
        weights.put(AssignmentType.MIDTERM, 0.0);
        weights.put(AssignmentType.FINAL, 0.0);
        weights.put(AssignmentType.UNASSIGNED, 100.0);
    }

    /**
     * Set a weight for a weight type.
     * @param assignmentType            The assignmentType object.
     * @param weight                    The weight value to be set.
     * @return                          True if set all weight types, else False.
     */
    public boolean setWeightType(AssignmentType assignmentType, double weight) {
        if (weight < 0 || weight > 100) {
            return false;
        }

        weights.put(assignmentType, weight);
        return true;
    }


    /**
     * Use another courses gradebook weight.
     * @param weights           GradebookWeight object.
     * @return                  True if set all weight types, else False.
     */
    public boolean setAllWeightType(GradebookWeight weights) {
        Map<AssignmentType, Double> newWeights = weights.getWeights();
        Map<AssignmentType, Double> oldWeights = new HashMap<>(this.weights);

        this.weights.putAll(newWeights);

        if (!isValid()) {
            this.weights = oldWeights;
            return false;
        }

        return true;
    }

    public Map<AssignmentType, Double> getWeights() {
        return new HashMap<>(weights);
    }

    public Double getWeight(AssignmentType assignmentType) {
        return weights.get(assignmentType);
    }

    public boolean isValid() {
        double total = 0.0;

        for (Double weight: weights.values()) {
            if (weight == null || weight < 0 || weight > 100) {
                return false;
            }

            total += weight;
        }

        return Math.abs(total-100.0) < 0.000001;
    }
}
