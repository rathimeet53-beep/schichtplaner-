package de.mayano.schichtplaner.solver;

import de.mayano.schichtplaner.domain.Employee;
import de.mayano.schichtplaner.domain.Shift;

import java.util.Map;

public record Schedule(Map<Shift, Employee> assignments) {

    public Schedule {
        assignments = Map.copyOf(assignments);
    }

    public int totalHoursFor(Employee employee) {
        return assignments.entrySet().stream()
                .filter(entry -> entry.getValue().equals(employee))
                .mapToInt(entry -> entry.getKey().durationHours())
                .sum();
    }
}