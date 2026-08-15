package com.fitlog.workout;

import com.fitlog.exception.ResourceNotFoundException;
import com.fitlog.exercise.Exercise;
import com.fitlog.exercise.ExerciseRepository;
import com.fitlog.user.User;
import com.fitlog.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;

    public WorkoutService(WorkoutRepository workoutRepository,
                          ExerciseRepository exerciseRepository,
                          UserRepository userRepository) {
        this.workoutRepository = workoutRepository;
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Workout> listForUser(Long userId) {
        return workoutRepository.findAllWithDetailsByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Workout getForUser(Long workoutId, Long userId) {
        return workoutRepository.findWithDetailsByIdAndUserId(workoutId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found"));
    }

    @Transactional
    public Workout create(Long userId, WorkoutForm form) {
        User user = userRepository.getReferenceById(userId);
        Workout workout = new Workout(user, form.getTitle(), form.getWorkoutDate(),
                form.getNotes(), form.getDurationMinutes());
        return workoutRepository.save(workout);
    }

    @Transactional
    public void update(Long userId, Long workoutId, WorkoutForm form) {
        Workout workout = getForUser(workoutId, userId);
        workout.update(form.getTitle(), form.getWorkoutDate(), form.getNotes(), form.getDurationMinutes());
    }

    @Transactional
    public void addExercise(Long userId, Long workoutId, AddExerciseForm form) {
        Workout workout = getForUser(workoutId, userId);
        Exercise exercise = exerciseRepository.findByIdAndUserId(form.getExerciseId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));

        WorkoutExercise workoutExercise = new WorkoutExercise(exercise, workout.nextSortOrder());
        if (form.getWeightKg() != null || form.getReps() != null) {
            workoutExercise.addSet(new ExerciseSet(1, form.getWeightKg(), form.getReps()));
        }
        workout.addWorkoutExercise(workoutExercise);
    }

    @Transactional
    public void addSet(Long userId, Long workoutId, Long workoutExerciseId, AddSetForm form) {
        Workout workout = getForUser(workoutId, userId);
        WorkoutExercise workoutExercise = findWorkoutExercise(workout, workoutExerciseId);
        workoutExercise.addSet(new ExerciseSet(workoutExercise.nextSetNumber(),
                form.getWeightKg(), form.getReps(), form.getRpe()));
    }

    @Transactional
    public void removeExercise(Long userId, Long workoutId, Long workoutExerciseId) {
        Workout workout = getForUser(workoutId, userId);
        workout.getWorkoutExercises().removeIf(we -> we.getId().equals(workoutExerciseId));
    }

    @Transactional
    public void removeSet(Long userId, Long workoutId, Long workoutExerciseId, Long setId) {
        Workout workout = getForUser(workoutId, userId);
        WorkoutExercise workoutExercise = findWorkoutExercise(workout, workoutExerciseId);
        workoutExercise.getSets().removeIf(s -> s.getId().equals(setId));
    }

    @Transactional
    public void updateSet(Long userId, Long workoutId, Long workoutExerciseId, Long setId, AddSetForm form) {
        Workout workout = getForUser(workoutId, userId);
        WorkoutExercise workoutExercise = findWorkoutExercise(workout, workoutExerciseId);
        ExerciseSet set = workoutExercise.getSets().stream()
                .filter(s -> s.getId().equals(setId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Set not found"));
        set.update(form.getWeightKg(), form.getReps(), form.getRpe());
    }

    @Transactional
    public void moveExercise(Long userId, Long workoutId, Long workoutExerciseId, boolean up) {
        Workout workout = getForUser(workoutId, userId);
        List<WorkoutExercise> ordered = workout.getWorkoutExercises().stream()
                .sorted(Comparator.comparingInt(WorkoutExercise::getSortOrder))
                .toList();

        int index = -1;
        for (int i = 0; i < ordered.size(); i++) {
            if (ordered.get(i).getId().equals(workoutExerciseId)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            throw new ResourceNotFoundException("Exercise not found in workout");
        }

        int target = up ? index - 1 : index + 1;
        if (target < 0 || target >= ordered.size()) {
            return;
        }

        int tmp = ordered.get(index).getSortOrder();
        ordered.get(index).setSortOrder(ordered.get(target).getSortOrder());
        ordered.get(target).setSortOrder(tmp);
    }

    @Transactional
    public void delete(Long userId, Long workoutId) {
        Workout workout = getForUser(workoutId, userId);
        workoutRepository.delete(workout);
    }

    @Transactional(readOnly = true)
    public long countForUser(Long userId) {
        return workoutRepository.countByUserId(userId);
    }

    private WorkoutExercise findWorkoutExercise(Workout workout, Long workoutExerciseId) {
        return workout.getWorkoutExercises().stream()
                .filter(we -> we.getId().equals(workoutExerciseId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found in workout"));
    }
}
