package com.fitlog.workout;

import com.fitlog.exercise.Exercise;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * One exercise performed within a workout, with its logged sets.
 */
@Entity
@Table(name = "workout_exercises")
public class WorkoutExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_id")
    private Workout workout;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id")
    private Exercise exercise;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    // Bidirectional + Set: same rationale as Workout.workoutExercises.
    @OneToMany(mappedBy = "workoutExercise", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("setNumber ASC")
    private Set<ExerciseSet> sets = new LinkedHashSet<>();

    protected WorkoutExercise() {
        // required by JPA
    }

    public WorkoutExercise(Exercise exercise, int sortOrder) {
        this.exercise = exercise;
        this.sortOrder = sortOrder;
    }

    public void addSet(ExerciseSet set) {
        set.setSetNumber(nextSetNumber());
        set.setWorkoutExercise(this);
        this.sets.add(set);
    }

    public int nextSetNumber() {
        return sets.stream()
                .mapToInt(ExerciseSet::getSetNumber)
                .max()
                .orElse(0) + 1;
    }

    public double totalVolume() {
        return sets.stream()
                .mapToDouble(s -> s.getWeightKg() * s.getReps())
                .sum();
    }

    public Long getId() {
        return id;
    }

    public Workout getWorkout() {
        return workout;
    }

    public void setWorkout(Workout workout) {
        this.workout = workout;
    }

    public Exercise getExercise() {
        return exercise;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Set<ExerciseSet> getSets() {
        return sets;
    }
}
