package com.fitlog.stats;

import com.fitlog.workout.Workout;

import java.time.LocalDate;
import java.util.List;

/**
 * Aggregated numbers and series shown on the dashboard.
 */
public record DashboardStats(
        long totalWorkouts,
        double totalVolume,
        long totalSets,
        long exerciseCount,
        double averageVolume,
        List<Workout> recentWorkouts,
        List<String> volumeLabels,
        List<Double> volumeData,
        List<TopLift> topLifts,
        long currentStreak,
        long thisWeekWorkouts,
        double thisWeekVolume,
        List<List<HeatmapDay>> heatmapWeeks
) {
    public record TopLift(String exerciseName, double maxWeight) {
    }

    public record HeatmapDay(LocalDate date, int count) {
    }
}
