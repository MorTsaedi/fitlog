package com.fitlog.routine;

import com.fitlog.exception.ResourceNotFoundException;
import com.fitlog.user.UserRepository;
import com.fitlog.workout.AddExerciseForm;
import com.fitlog.workout.Workout;
import com.fitlog.workout.WorkoutForm;
import com.fitlog.workout.WorkoutService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RoutineService {

    private final RoutineRepository routineRepository;
    private final UserRepository userRepository;
    private final WorkoutService workoutService;

    public RoutineService(RoutineRepository routineRepository,
                          UserRepository userRepository,
                          WorkoutService workoutService) {
        this.routineRepository = routineRepository;
        this.userRepository = userRepository;
        this.workoutService = workoutService;
    }

    @Transactional(readOnly = true)
    public List<Routine> listForUser(Long userId) {
        return routineRepository.findAllWithExercisesByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Routine getForUser(Long userId, Long routineId) {
        return routineRepository.findWithExercisesByIdAndUserId(routineId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Routine not found"));
    }

    @Transactional
    public Routine create(Long userId, String name) {
        return routineRepository.save(new Routine(userRepository.getReferenceById(userId), name));
    }

    @Transactional
    public Routine saveFromWorkout(Long userId, Long workoutId, String name) {
        Workout workout = workoutService.getForUser(workoutId, userId);
        Routine routine = new Routine(userRepository.getReferenceById(userId), name);
        workout.getWorkoutExercises().forEach(we ->
                routine.addExercise(new RoutineExercise(we.getExercise())));
        return routineRepository.save(routine);
    }

    @Transactional
    public Workout startWorkout(Long userId, Long routineId) {
        Routine routine = getForUser(userId, routineId);
        Workout workout = workoutService.create(userId,
                new WorkoutForm(routine.getName(), LocalDate.now(), null, null));
        routine.getRoutineExercises().forEach(re ->
                workoutService.addExercise(userId, workout.getId(),
                        new AddExerciseForm(re.getExercise().getId(), null, null)));
        return workout;
    }

    @Transactional
    public void delete(Long userId, Long routineId) {
        Routine routine = getForUser(userId, routineId);
        routineRepository.delete(routine);
    }
}
