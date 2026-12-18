package de.mayano.schichtplaner.domain;

import java.util.Set;

public record Employee(
        String id,
        String name,
        EmployeeRole role,
        int maxHoursPerWeek,
        Set<ShiftType> qualifiedShifts
) {
    public Employee {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Employee id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Employee name must not be blank");
        }
        if (role == null) {
            throw new IllegalArgumentException("Employee role must not be null");
        }
        if (maxHoursPerWeek <= 0) {
            throw new IllegalArgumentException("maxHoursPerWeek must be positive");
        }
        if (qualifiedShifts == null || qualifiedShifts.isEmpty()) {
            throw new IllegalArgumentException("Employee must be qualified for at least one shift type");
        }
        qualifiedShifts = Set.copyOf(qualifiedShifts);
    }

    public boolean canWork(ShiftType shiftType) {
        return qualifiedShifts.contains(shiftType);
    }
}