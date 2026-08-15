package com.fitlog.workout;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Form for appending a single set to an exercise in a workout.
 */
public class AddSetForm {

    @NotNull(message = "Weight is required")
    @DecimalMin(value = "0.0", message = "Weight cannot be negative")
    private Double weightKg;

    @NotNull(message = "Reps are required")
    @Min(value = 1, message = "Reps must be at least 1")
    @Max(value = 1000, message = "Reps must be 1000 or fewer")
    private Integer reps;

    @Min(value = 1, message = "RPE must be between 1 and 10")
    @Max(value = 10, message = "RPE must be between 1 and 10")
    private Integer rpe;

    public AddSetForm() {
    }

    public AddSetForm(Double weightKg, Integer reps) {
        this(weightKg, reps, null);
    }

    public AddSetForm(Double weightKg, Integer reps, Integer rpe) {
        this.weightKg = weightKg;
        this.reps = reps;
        this.rpe = rpe;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
    }

    public Integer getReps() {
        return reps;
    }

    public void setReps(Integer reps) {
        this.reps = reps;
    }

    public Integer getRpe() {
        return rpe;
    }

    public void setRpe(Integer rpe) {
        this.rpe = rpe;
    }
}
