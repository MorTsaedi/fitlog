package com.fitlog.stats;

import com.fitlog.exercise.ExerciseRepository;
import com.fitlog.workout.Workout;
import com.fitlog.workout.WorkoutExercise;
import com.fitlog.workout.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class StatsService {

    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("MMM d");
    private static final int CHART_LIMIT = 10;
    private static final int RECENT_LIMIT = 5;
    private static final int TOP_LIFTS_LIMIT = 5;
    private static final int HEATMAP_WEEKS = 16;

    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;

    public StatsService(WorkoutRepository workoutRepository, ExerciseRepository exerciseRepository) {
        this.workoutRepository = workoutRepository;
        this.exerciseRepository = exerciseRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStats dashboard(Long userId) {
        // Already ordered by workout date desc from the repository query.
        List<Workout> workouts = workoutRepository.findAllWithDetailsByUserId(userId);

        long totalWorkouts = workouts.size();
        double totalVolume = workouts.stream().mapToDouble(Workout::totalVolume).sum();
        long totalSets = workouts.stream()
                .flatMap(w -> w.getWorkoutExercises().stream())
                .mapToLong(we -> we.getSets().size())
                .sum();
        long exerciseCount = exerciseRepository.countByUserId(userId);
        double averageVolume = totalWorkouts == 0 ? 0 : totalVolume / totalWorkouts;

        List<Workout> recentWorkouts = workouts.stream().limit(RECENT_LIMIT).toList();

        List<Workout> chartWorkouts = workouts.stream()
                .limit(CHART_LIMIT)
                .sorted(Comparator.comparing(Workout::getWorkoutDate).thenComparing(Workout::getId))
                .toList();
        List<String> volumeLabels = new ArrayList<>();
        List<Double> volumeData = new ArrayList<>();
        for (Workout w : chartWorkouts) {
            volumeLabels.add(w.getWorkoutDate().format(LABEL));
            volumeData.add(w.totalVolume());
        }

        Map<String, Double> bestPerExercise = new TreeMap<>();
        for (Workout w : workouts) {
            for (WorkoutExercise we : w.getWorkoutExercises()) {
                for (var s : we.getSets()) {
                    bestPerExercise.merge(we.getExercise().getName(), s.getWeightKg(), Math::max);
                }
            }
        }
        List<DashboardStats.TopLift> topLifts = bestPerExercise.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(TOP_LIFTS_LIMIT)
                .map(e -> new DashboardStats.TopLift(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        // Streak + weekly summary + activity heatmap.
        Set<LocalDate> workoutDates = workouts.stream()
                .map(Workout::getWorkoutDate)
                .collect(Collectors.toCollection(HashSet::new));
        long streak = computeStreak(workoutDates);

        LocalDate weekStart = LocalDate.now().with(DayOfWeek.MONDAY);
        List<Workout> thisWeek = workouts.stream()
                .filter(w -> !w.getWorkoutDate().isBefore(weekStart))
                .toList();
        long thisWeekWorkouts = thisWeek.size();
        double thisWeekVolume = thisWeek.stream().mapToDouble(Workout::totalVolume).sum();

        Map<LocalDate, Integer> countsByDate = new HashMap<>();
        for (LocalDate d : workoutDates) {
            countsByDate.put(d, 1); // one workout per day is the norm; dedupe by date
        }
        List<List<DashboardStats.HeatmapDay>> heatmap = buildHeatmap(countsByDate);

        return new DashboardStats(totalWorkouts, totalVolume, totalSets, exerciseCount,
                averageVolume, recentWorkouts, volumeLabels, volumeData, topLifts,
                streak, thisWeekWorkouts, thisWeekVolume, heatmap);
    }

    private static long computeStreak(Set<LocalDate> dates) {
        LocalDate day = LocalDate.now();
        if (!dates.contains(day)) {
            day = day.minusDays(1);
        }
        long streak = 0;
        while (dates.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }

    private static List<List<DashboardStats.HeatmapDay>> buildHeatmap(Map<LocalDate, Integer> countsByDate) {
        LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
        List<List<DashboardStats.HeatmapDay>> weeks = new ArrayList<>();
        for (int w = HEATMAP_WEEKS - 1; w >= 0; w--) {
            LocalDate weekStart = monday.minusWeeks(w);
            List<DashboardStats.HeatmapDay> week = new ArrayList<>();
            for (int d = 0; d < 7; d++) {
                LocalDate date = weekStart.plusDays(d);
                week.add(new DashboardStats.HeatmapDay(date, countsByDate.getOrDefault(date, 0)));
            }
            weeks.add(week);
        }
        return weeks;
    }
}
