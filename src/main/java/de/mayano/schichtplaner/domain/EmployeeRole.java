package de.mayano.schichtplaner.domain;

public enum EmployeeRole {
    FULL_TIME(40),
    PART_TIME(30),
    WERKSTUDENT(20);

    private final int defaultMaxWeeklyHours;

    EmployeeRole(int defaultMaxWeeklyHours) {
        this.defaultMaxWeeklyHours = defaultMaxWeeklyHours;
    }

    public int getDefaultMaxWeeklyHours() {
        return defaultMaxWeeklyHours;
    }
}