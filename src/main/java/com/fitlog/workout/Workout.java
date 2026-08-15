package com.fitlog.workout;

import com.fitlog.user.User;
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

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A single training session owned by a user, made up of ordered exercises.
 */
@Entity
@Table(name = "workouts")
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(name = "workout_date", nullable = false)
    private LocalDate workoutDate;

    @Column(length = 1000)
    private String notes;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    // Bidirectional + Set: the child owns the FK (so Hibernate inserts it
    // directly, satisfying the NOT NULL column), and a Set avoids the
    // "multiple bag fetch" error when eager-fetching the full graph.
    @OneToMany(mappedBy = "workout", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private Set<WorkoutExercise> workoutExercises = new LinkedHashSet<>();

    protected Workout() {
        // required by JPA
    }

    public Workout(User user, String title, LocalDate workoutDate, String notes) {
        this(user, title, workoutDate, notes, null);
    }

    public Workout(User user, String title, LocalDate workoutDate, String notes, Integer durationMinutes) {
        this.user = user;
        this.title = title;
        this.workoutDate = workoutDate;
        this.notes = notes;
        this.durationMinutes = durationMinutes;
        this.createdAt = Instant.now();
    }

    public void addWorkoutExercise(WorkoutExercise workoutExercise) {
        workoutExercise.setSortOrder(nextSortOrder());
        workoutExercise.setWorkout(this);
        this.workoutExercises.add(workoutExercise);
    }

    public void update(String title, LocalDate workoutDate, String notes, Integer durationMinutes) {
        this.title = title;
        this.workoutDate = workoutDate;
        this.notes = notes;
        this.durationMinutes = durationMinutes;
    }

    public int nextSortOrder() {
        return workoutExercises.stream()
                .mapToInt(WorkoutExercise::getSortOrder)
                .max()
                .orElse(0) + 1;
    }

    public double totalVolume() {
        return workoutExercises.stream()
                .mapToDouble(WorkoutExercise::totalVolume)
                .sum();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getWorkoutDate() {
        return workoutDate;
    }

    public String getNotes() {
        return notes;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Set<WorkoutExercise> getWorkoutExercises() {
        return workoutExercises;
    }
}
