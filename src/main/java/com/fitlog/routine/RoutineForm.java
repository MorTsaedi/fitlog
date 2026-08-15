package com.fitlog.routine;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RoutineForm {

    @NotBlank(message = "Name is required")
    @Size(max = 120, message = "Name must be 120 characters or fewer")
    private String name;

    public RoutineForm() {
    }

    public RoutineForm(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
