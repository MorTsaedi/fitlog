package com.fitlog.exercise;

/**
 * Equipment category of an exercise.
 */
public enum ExerciseCategory {
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    MACHINE("Machine"),
    CABLE("Cable"),
    BODYWEIGHT("Bodyweight"),
    KETTLEBELL("Kettlebell"),
    CARDIO("Cardio");

    private final String label;

    ExerciseCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
