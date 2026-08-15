package com.fitlog.routine;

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
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A reusable workout template: an ordered list of exercises.
 */
@Entity
@Table(name = "routines")
public class Routine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "routine", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private Set<RoutineExercise> routineExercises = new LinkedHashSet<>();

    protected Routine() {
        // required by JPA
    }

    public Routine(User user, String name) {
        this.user = user;
        this.name = name;
        this.createdAt = Instant.now();
    }

    public void addExercise(RoutineExercise routineExercise) {
        routineExercise.setSortOrder(nextSortOrder());
        routineExercise.setRoutine(this);
        this.routineExercises.add(routineExercise);
    }

    public int nextSortOrder() {
        return routineExercises.stream()
                .mapToInt(RoutineExercise::getSortOrder)
                .max()
                .orElse(0) + 1;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getName() {
        return name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Set<RoutineExercise> getRoutineExercises() {
        return routineExercises;
    }
}
