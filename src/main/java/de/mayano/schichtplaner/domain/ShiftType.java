package de.mayano.schichtplaner.domain;

import java.time.LocalTime;

public enum ShiftType {
    EARLY(LocalTime.of(6, 0), LocalTime.of(14, 0), 8),
    LATE(LocalTime.of(14, 0), LocalTime.of(22, 0), 8),
    NIGHT(LocalTime.of(22, 0), LocalTime.of(6, 0), 8);

    private final LocalTime startTime;
    private final LocalTime endTime;
    private final int durationHours;

    ShiftType(LocalTime startTime, LocalTime endTime, int durationHours) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationHours = durationHours;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getDurationHours() {
        return durationHours;
    }
}