package de.mayano.schichtplaner.domain;

import java.time.DayOfWeek;

public record Shift(String id, DayOfWeek day, ShiftType type) {
    public Shift {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Shift id must not be blank");
        }
        if (day == null) {
            throw new IllegalArgumentException("Shift day must not be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("Shift type must not be null");
        }
    }

    public int durationHours() {
        return type.getDurationHours();
    }
}