package com.fitlog.exercise;

import com.fitlog.exception.ResourceNotFoundException;
import com.fitlog.user.User;
import com.fitlog.user.UserRepository;
import com.fitlog.workout.ExerciseSetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final ExerciseSetRepository exerciseSetRepository;

    public ExerciseService(ExerciseRepository exerciseRepository,
                           UserRepository userRepository,
                           ExerciseSetRepository exerciseSetRepository) {
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
        this.exerciseSetRepository = exerciseSetRepository;
    }

    @Transactional(readOnly = true)
    public List<Exercise> listForUser(Long userId) {
        return exerciseRepository.findAllByUserIdOrderByNameAsc(userId);
    }

    @Transactional
    public Exercise create(Long userId, ExerciseForm form) {
        User user = userRepository.getReferenceById(userId);
        Exercise exercise = new Exercise(user, form.getName(), form.getMuscleGroup(), form.getCategory(), form.getDescription());
        return exerciseRepository.save(exercise);
    }

    @Transactional
    public Exercise update(Long userId, Long exerciseId, ExerciseForm form) {
        Exercise exercise = getForUser(userId, exerciseId);
        exercise.update(form.getName(), form.getMuscleGroup(), form.getCategory(), form.getDescription());
        return exercise;
    }

    @Transactional
    public void delete(Long userId, Long exerciseId) {
        Exercise exercise = getForUser(userId, exerciseId);
        exerciseRepository.delete(exercise);
    }

    @Transactional(readOnly = true)
    public Exercise getForUser(Long userId, Long exerciseId) {
        return exerciseRepository.findByIdAndUserId(exerciseId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));
    }

    @Transactional(readOnly = true)
    public List<ExerciseSetRepository.SetHistoryEntry> listSetHistory(Long userId, Long exerciseId) {
        getForUser(userId, exerciseId); // 404 if not owned by this user
        return exerciseSetRepository.findHistoryByExerciseAndUser(exerciseId, userId);
    }

    @Transactional(readOnly = true)
    public Optional<ExerciseSetRepository.LastSet> lastSetBefore(Long userId, Long exerciseId, Long workoutId) {
        return exerciseSetRepository.findLastBefore(exerciseId, userId, workoutId).stream().findFirst();
    }

    /**
     * Seeds a starter catalog for a newly registered user so the app is useful
     * immediately after signup.
     */
    @Transactional
    public void seedDefaultExercises(User user) {
        record Seed(String name, MuscleGroup muscle, ExerciseCategory category) {}

        List<Seed> seeds = List.of(
                new Seed("Bench Press", MuscleGroup.CHEST, ExerciseCategory.BARBELL),
                new Seed("Squat", MuscleGroup.LEGS, ExerciseCategory.BARBELL),
                new Seed("Deadlift", MuscleGroup.BACK, ExerciseCategory.BARBELL),
                new Seed("Overhead Press", MuscleGroup.SHOULDERS, ExerciseCategory.BARBELL),
                new Seed("Barbell Row", MuscleGroup.BACK, ExerciseCategory.BARBELL),
                new Seed("Pull-up", MuscleGroup.BACK, ExerciseCategory.BODYWEIGHT),
                new Seed("Push-up", MuscleGroup.CHEST, ExerciseCategory.BODYWEIGHT),
                new Seed("Plank", MuscleGroup.CORE, ExerciseCategory.BODYWEIGHT)
        );

        for (Seed seed : seeds) {
            exerciseRepository.save(
                    new Exercise(user, seed.name(), seed.muscle(), seed.category(), null));
        }
    }
}
