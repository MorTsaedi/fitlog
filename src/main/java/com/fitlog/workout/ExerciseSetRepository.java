package com.fitlog.workout;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ExerciseSetRepository extends JpaRepository<ExerciseSet, Long> {

    /**
     * All logged sets of a given exercise across the user's workouts, newest
     * first. Used for the exercise detail page (history + personal records).
     */
    @Query("""
            select w.workoutDate as workoutDate,
                   s.weightKg as weightKg,
                   s.reps as reps,
                   w.title as title,
                   w.id as workoutId
            from ExerciseSet s
            join s.workoutExercise we
            join we.workout w
            where we.exercise.id = :exerciseId
              and w.user.id = :userId
            order by w.workoutDate desc, s.setNumber asc
            """)
    List<SetHistoryEntry> findHistoryByExerciseAndUser(@Param("exerciseId") Long exerciseId,
                                                       @Param("userId") Long userId);

    /**
     * Most recent set of an exercise logged in an earlier workout (used to show
     * a "last time" hint while logging).
     */
    @Query("""
            select s.weightKg as weightKg, s.reps as reps
            from ExerciseSet s
            join s.workoutExercise we
            join we.workout w
            where we.exercise.id = :exerciseId
              and w.user.id = :userId
              and w.id <> :workoutId
            order by w.workoutDate desc, s.weightKg desc
            """)
    List<LastSet> findLastBefore(@Param("exerciseId") Long exerciseId,
                                 @Param("userId") Long userId,
                                 @Param("workoutId") Long workoutId);

    interface SetHistoryEntry {
        LocalDate getWorkoutDate();

        double getWeightKg();

        int getReps();

        String getTitle();

        Long getWorkoutId();
    }

    interface LastSet {
        double getWeightKg();

        int getReps();
    }
}
