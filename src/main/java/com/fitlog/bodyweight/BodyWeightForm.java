package com.fitlog.bodyweight;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class BodyWeightForm {

    @NotNull(message = "Weight is required")
    @DecimalMin(value = "1.0", message = "Weight must be at least 1 kg")
    private Double weightKg;

    @NotNull(message = "Date is required")
    private LocalDate recordedOn;

    @Size(max = 255, message = "Note must be 255 characters or fewer")
    private String note;

    public BodyWeightForm() {
    }

    public BodyWeightForm(Double weightKg, LocalDate recordedOn, String note) {
        this.weightKg = weightKg;
        this.recordedOn = recordedOn;
        this.note = note;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
    }

    public LocalDate getRecordedOn() {
        return recordedOn;
    }

    public void setRecordedOn(LocalDate recordedOn) {
        this.recordedOn = recordedOn;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
