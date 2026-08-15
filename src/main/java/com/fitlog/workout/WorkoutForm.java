package com.fitlog.workout;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Form backing workout creation.
 */
public class WorkoutForm {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title must be 120 characters or fewer")
    private String title;

    @NotNull(message = "Date is required")
    private LocalDate workoutDate;

    @Size(max = 1000, message = "Notes must be 1000 characters or fewer")
    private String notes;

    @Min(value = 1, message = "Duration must be at least 1 minute")
    @Max(value = 1440, message = "Duration must be 1440 minutes or fewer")
    private Integer durationMinutes;

    public WorkoutForm() {
    }

    public WorkoutForm(String title, LocalDate workoutDate, String notes) {
        this(title, workoutDate, notes, null);
    }

    public WorkoutForm(String title, LocalDate workoutDate, String notes, Integer durationMinutes) {
        this.title = title;
        this.workoutDate = workoutDate;
        this.notes = notes;
        this.durationMinutes = durationMinutes;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getWorkoutDate() {
        return workoutDate;
    }

    public void setWorkoutDate(LocalDate workoutDate) {
        this.workoutDate = workoutDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
