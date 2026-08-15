package com.fitlog.workout;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    /**
     * Loads a user's workouts with the full graph (exercises + sets) eagerly so
     * views can render without triggering lazy loading outside a transaction
     * (open-in-view is disabled).
     */
    @Query("""
            select distinct w
            from Workout w
            left join fetch w.workoutExercises we
            left join fetch we.exercise
            left join fetch we.sets
            where w.user.id = :userId
            order by w.workoutDate desc, w.id desc
            """)
    List<Workout> findAllWithDetailsByUserId(@Param("userId") Long userId);

    @Query("""
            select w
            from Workout w
            left join fetch w.workoutExercises we
            left join fetch we.exercise
            left join fetch we.sets
            where w.id = :id and w.user.id = :userId
            """)
    Optional<Workout> findWithDetailsByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    long countByUserId(Long userId);
}
