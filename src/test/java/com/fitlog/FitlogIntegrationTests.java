package com.fitlog;

import com.fitlog.bodyweight.BodyWeightForm;
import com.fitlog.bodyweight.BodyWeightService;
import com.fitlog.exercise.Exercise;
import com.fitlog.exercise.ExerciseCategory;
import com.fitlog.exercise.ExerciseForm;
import com.fitlog.exercise.ExerciseService;
import com.fitlog.exercise.MuscleGroup;
import com.fitlog.routine.Routine;
import com.fitlog.routine.RoutineService;
import com.fitlog.stats.StatsService;
import com.fitlog.user.RegistrationForm;
import com.fitlog.user.User;
import com.fitlog.user.UserService;
import com.fitlog.workout.AddExerciseForm;
import com.fitlog.workout.AddSetForm;
import com.fitlog.workout.Workout;
import com.fitlog.workout.WorkoutExercise;
import com.fitlog.workout.WorkoutForm;
import com.fitlog.workout.WorkoutService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FitlogIntegrationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private ExerciseService exerciseService;

    @Autowired
    private WorkoutService workoutService;

    @Autowired
    private StatsService statsService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private BodyWeightService bodyWeightService;

    @Autowired
    private RoutineService routineService;

    private User user;

    @BeforeEach
    void setUp() {
        user = userService.register(new RegistrationForm(
                "Test User", "test@example.com", "password123", "password123"));
    }

    @Test
    void registrationSeedsDefaultExercises() {
        assertThat(exerciseService.listForUser(user.getId()))
                .extracting(Exercise::getName)
                .contains("Bench Press", "Squat", "Deadlift");
    }

    @Test
    void exerciseCrudRoundTrip() {
        Exercise created = exerciseService.create(user.getId(), new ExerciseForm(
                "Hammer Curl", MuscleGroup.BICEPS, ExerciseCategory.DUMBBELL, "Elbows tucked"));
        assertThat(created.getId()).isNotNull();

        Exercise updated = exerciseService.update(user.getId(), created.getId(), new ExerciseForm(
                "Hammer Curl", MuscleGroup.BICEPS, ExerciseCategory.DUMBBELL, "Slow negatives"));
        assertThat(updated.getDescription()).isEqualTo("Slow negatives");

        exerciseService.delete(user.getId(), created.getId());
        assertThat(exerciseService.listForUser(user.getId()))
                .extracting(Exercise::getId)
                .doesNotContain(created.getId());
    }

    @Test
    void workoutLifecycleComputesVolumeAndLoadsDetail() {
        Workout workout = workoutService.create(user.getId(), new WorkoutForm(
                "Push day", LocalDate.of(2026, 8, 16), "Heavy"));

        Exercise bench = exerciseService.listForUser(user.getId()).stream()
                .filter(e -> e.getName().equals("Bench Press"))
                .findFirst()
                .orElseThrow();

        // Add exercise with a first set, then append a second set.
        workoutService.addExercise(user.getId(), workout.getId(),
                new AddExerciseForm(bench.getId(), 60.0, 8));
        workoutService.addSet(user.getId(), workout.getId(),
                firstWorkoutExerciseId(user.getId(), workout.getId()), new AddSetForm(80.0, 5));

        Workout loaded = workoutService.getForUser(workout.getId(), user.getId());
        assertThat(loaded.getWorkoutExercises()).hasSize(1);
        WorkoutExercise workoutExercise = loaded.getWorkoutExercises().iterator().next();
        assertThat(workoutExercise.getSets()).hasSize(2);
        // 60 * 8 + 80 * 5 = 880 kg
        assertThat(loaded.totalVolume()).isEqualTo(880.0);

        // The list view query (which eagerly fetches the full graph) must also work.
        assertThat(workoutService.listForUser(user.getId())).hasSize(1);
    }

    @Test
    void workoutCanBeEditedAndSetsRemoved() {
        Workout workout = workoutService.create(user.getId(), new WorkoutForm(
                "Leg day", LocalDate.of(2026, 8, 1), "Original notes"));

        Exercise squat = exerciseService.listForUser(user.getId()).stream()
                .filter(e -> e.getName().equals("Squat"))
                .findFirst()
                .orElseThrow();

        workoutService.addExercise(user.getId(), workout.getId(),
                new AddExerciseForm(squat.getId(), 100.0, 5));
        Long workoutExerciseId = firstWorkoutExerciseId(user.getId(), workout.getId());
        workoutService.addSet(user.getId(), workout.getId(), workoutExerciseId, new AddSetForm(120.0, 3));

        workoutService.update(user.getId(), workout.getId(), new WorkoutForm(
                "Leg day (heavy)", LocalDate.of(2026, 8, 2), "Updated notes"));

        Workout loaded = workoutService.getForUser(workout.getId(), user.getId());
        assertThat(loaded.getTitle()).isEqualTo("Leg day (heavy)");
        assertThat(loaded.getWorkoutDate()).isEqualTo(LocalDate.of(2026, 8, 2));
        assertThat(loaded.getNotes()).isEqualTo("Updated notes");

        WorkoutExercise workoutExercise = loaded.getWorkoutExercises().iterator().next();
        Long firstSetId = workoutExercise.getSets().iterator().next().getId();
        workoutService.removeSet(user.getId(), workout.getId(), workoutExerciseId, firstSetId);

        Workout afterRemove = workoutService.getForUser(workout.getId(), user.getId());
        assertThat(afterRemove.getWorkoutExercises().iterator().next().getSets()).hasSize(1);
    }

    @Test
    void setsCanBeEditedAndHistoryIsTracked() {
        Workout workout = workoutService.create(user.getId(), new WorkoutForm(
                "Push day", LocalDate.of(2026, 8, 16), null));
        Exercise bench = findSeededExercise("Bench Press");
        workoutService.addExercise(user.getId(), workout.getId(),
                new AddExerciseForm(bench.getId(), 60.0, 8));
        Long weId = firstWorkoutExerciseId(user.getId(), workout.getId());
        workoutService.addSet(user.getId(), workout.getId(), weId, new AddSetForm(80.0, 5));

        Long setId = workoutService.getForUser(workout.getId(), user.getId())
                .getWorkoutExercises().iterator().next().getSets().iterator().next().getId();
        workoutService.updateSet(user.getId(), workout.getId(), weId, setId, new AddSetForm(90.0, 4));

        Workout loaded = workoutService.getForUser(workout.getId(), user.getId());
        assertThat(loaded.getWorkoutExercises().iterator().next().getSets())
                .anyMatch(s -> s.getWeightKg() == 90.0 && s.getReps() == 4);

        var history = exerciseService.listSetHistory(user.getId(), bench.getId());
        assertThat(history).hasSize(2);
        assertThat(history).allMatch(h -> h.getWorkoutId().equals(workout.getId()));
    }

    @Test
    void exercisesCanBeReordered() {
        Workout workout = workoutService.create(user.getId(), new WorkoutForm(
                "Full body", LocalDate.of(2026, 8, 16), null));
        Exercise bench = findSeededExercise("Bench Press");
        Exercise squat = findSeededExercise("Squat");

        workoutService.addExercise(user.getId(), workout.getId(), new AddExerciseForm(bench.getId(), null, null));
        workoutService.addExercise(user.getId(), workout.getId(), new AddExerciseForm(squat.getId(), null, null));

        List<WorkoutExercise> ordered = List.copyOf(workoutService.getForUser(workout.getId(), user.getId())
                .getWorkoutExercises());
        assertThat(ordered).extracting(we -> we.getExercise().getName())
                .containsExactly("Bench Press", "Squat");

        workoutService.moveExercise(user.getId(), workout.getId(), ordered.get(0).getId(), false);

        // Simulate a new request: flush the swap and clear the first-level cache
        // so the reload re-fetches and re-orders the collection.
        entityManager.flush();
        entityManager.clear();

        List<WorkoutExercise> reordered = List.copyOf(workoutService.getForUser(workout.getId(), user.getId())
                .getWorkoutExercises());
        assertThat(reordered).extracting(we -> we.getExercise().getName())
                .containsExactly("Squat", "Bench Press");
    }

    @Test
    void dashboardStatsAreComputed() {
        Workout workout = workoutService.create(user.getId(), new WorkoutForm(
                "Push day", LocalDate.of(2026, 8, 16), null));
        workoutService.addExercise(user.getId(), workout.getId(),
                new AddExerciseForm(findSeededExercise("Bench Press").getId(), 60.0, 8));

        var stats = statsService.dashboard(user.getId());
        assertThat(stats.totalWorkouts()).isEqualTo(1);
        assertThat(stats.totalVolume()).isEqualTo(480.0);
        assertThat(stats.totalSets()).isEqualTo(1);
        assertThat(stats.exerciseCount()).isGreaterThanOrEqualTo(8);
        assertThat(stats.volumeData()).containsExactly(480.0);
        assertThat(stats.recentWorkouts()).hasSize(1);
    }

    @Test
    void setRpeAndWorkoutDurationArePersisted() {
        Workout workout = workoutService.create(user.getId(), new WorkoutForm(
                "Push day", LocalDate.of(2026, 8, 16), null, 55));
        workoutService.addExercise(user.getId(), workout.getId(),
                new AddExerciseForm(findSeededExercise("Bench Press").getId(), 60.0, 8));
        Long weId = firstWorkoutExerciseId(user.getId(), workout.getId());
        workoutService.addSet(user.getId(), workout.getId(), weId, new AddSetForm(80.0, 5, 8));

        Workout loaded = workoutService.getForUser(workout.getId(), user.getId());
        assertThat(loaded.getDurationMinutes()).isEqualTo(55);
        assertThat(loaded.getWorkoutExercises().iterator().next().getSets())
                .anyMatch(s -> s.getRpe() != null && s.getRpe() == 8);
    }

    @Test
    void bodyweightCanBeLoggedAndListed() {
        bodyWeightService.add(user.getId(), new BodyWeightForm(82.5, LocalDate.of(2026, 8, 16), "Morning"));
        bodyWeightService.add(user.getId(), new BodyWeightForm(81.0, LocalDate.of(2026, 8, 10), null));

        var entries = bodyWeightService.listForUser(user.getId());
        assertThat(entries).hasSize(2);
        assertThat(entries.get(0).getWeightKg()).isEqualTo(82.5); // newest first
        assertThat(bodyWeightService.latestForUser(user.getId())).isPresent();

        bodyWeightService.delete(user.getId(), entries.get(1).getId());
        assertThat(bodyWeightService.listForUser(user.getId())).hasSize(1);
    }

    @Test
    void routineCanBeSavedStartedAndDeleted() {
        Workout workout = workoutService.create(user.getId(), new WorkoutForm(
                "Push day", LocalDate.of(2026, 8, 16), null));
        workoutService.addExercise(user.getId(), workout.getId(),
                new AddExerciseForm(findSeededExercise("Bench Press").getId(), 60.0, 8));
        workoutService.addExercise(user.getId(), workout.getId(),
                new AddExerciseForm(findSeededExercise("Squat").getId(), null, null));

        Routine routine = routineService.saveFromWorkout(user.getId(), workout.getId(), "Push day");
        assertThat(routine.getRoutineExercises()).hasSize(2);
        assertThat(routineService.listForUser(user.getId())).hasSize(1);

        Workout started = routineService.startWorkout(user.getId(), routine.getId());
        assertThat(started.getTitle()).isEqualTo("Push day");
        assertThat(workoutService.getForUser(started.getId(), user.getId()).getWorkoutExercises()).hasSize(2);

        routineService.delete(user.getId(), routine.getId());
        assertThat(routineService.listForUser(user.getId())).isEmpty();
    }

    @Test
    void streakAndHeatmapAreComputed() {
        workoutService.create(user.getId(), new WorkoutForm(
                "Today", LocalDate.now(), null));

        var stats = statsService.dashboard(user.getId());
        assertThat(stats.currentStreak()).isGreaterThanOrEqualTo(1);
        assertThat(stats.thisWeekWorkouts()).isGreaterThanOrEqualTo(1);
        assertThat(stats.heatmapWeeks()).hasSize(16);
        assertThat(stats.heatmapWeeks()).allMatch(week -> week.size() == 7);
    }

    private Exercise findSeededExercise(String name) {
        return exerciseService.listForUser(user.getId()).stream()
                .filter(e -> e.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private Long firstWorkoutExerciseId(Long userId, Long workoutId) {
        return workoutService.getForUser(workoutId, userId)
                .getWorkoutExercises().iterator().next().getId();
    }
}
