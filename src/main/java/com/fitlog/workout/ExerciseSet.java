package com.fitlog.workout;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * A single set of an exercise: a weight (kg) performed for a number of reps.
 */
@Entity
@Table(name = "exercise_sets")
public class ExerciseSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_exercise_id")
    private WorkoutExercise workoutExercise;

    @Column(name = "set_number", nullable = false)
    private int setNumber;

    @Column(name = "weight_kg", nullable = false)
    private double weightKg;

    @Column(nullable = false)
    private int reps;

    /**
     * Optional Rate of Perceived Exertion (1-10).
     */
    private Integer rpe;

    protected ExerciseSet() {
        // required by JPA
    }

    public ExerciseSet(int setNumber, double weightKg, int reps) {
        this.setNumber = setNumber;
        this.weightKg = weightKg;
        this.reps = reps;
    }

    public ExerciseSet(int setNumber, double weightKg, int reps, Integer rpe) {
        this.setNumber = setNumber;
        this.weightKg = weightKg;
        this.reps = reps;
        this.rpe = rpe;
    }

    public Long getId() {
        return id;
    }

    public WorkoutExercise getWorkoutExercise() {
        return workoutExercise;
    }

    public void setWorkoutExercise(WorkoutExercise workoutExercise) {
        this.workoutExercise = workoutExercise;
    }

    public void update(double weightKg, int reps, Integer rpe) {
        this.weightKg = weightKg;
        this.reps = reps;
        this.rpe = rpe;
    }

    public int getSetNumber() {
        return setNumber;
    }

    public void setSetNumber(int setNumber) {
        this.setNumber = setNumber;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public int getReps() {
        return reps;
    }

    public Integer getRpe() {
        return rpe;
    }

    public void setRpe(Integer rpe) {
        this.rpe = rpe;
    }
}
