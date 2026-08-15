package com.fitlog.workout;

import jakarta.validation.constraints.NotNull;

/**
 * Form for adding an exercise to a workout. The first set is optional; when
 * provided, both weight and reps must be present.
 */
public class AddExerciseForm {

    @NotNull(message = "Please select an exercise")
    private Long exerciseId;

    private Double weightKg;

    private Integer reps;

    public AddExerciseForm() {
    }

    public AddExerciseForm(Long exerciseId, Double weightKg, Integer reps) {
        this.exerciseId = exerciseId;
        this.weightKg = weightKg;
        this.reps = reps;
    }

    public Long getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(Long exerciseId) {
        this.exerciseId = exerciseId;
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
}
