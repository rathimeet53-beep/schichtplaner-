package de.mayano.schichtplaner.solver;

import de.mayano.schichtplaner.domain.Employee;
import de.mayano.schichtplaner.domain.Shift;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BacktrackingScheduler {

    private final ScheduleValidator validator = new ScheduleValidator();

    public Optional<Schedule> solve(List<Shift> shifts, List<Employee> employees) {
        Map<Shift, Employee> assignments = new LinkedHashMap<>();
        if (backtrack(0, shifts, employees, assignments)) {
            return Optional.of(new Schedule(assignments));
        }
        return Optional.empty();
    }

    private boolean backtrack(
            int shiftIndex,
            List<Shift> shifts,
            List<Employee> employees,
            Map<Shift, Employee> assignments
    ) {
        if (shiftIndex == shifts.size()) {
            return true;
        }

        Shift currentShift = shifts.get(shiftIndex);
        for (Employee employee : employees) {
            if (validator.canAssign(employee, currentShift, assignments)) {
                assignments.put(currentShift, employee);
                if (backtrack(shiftIndex + 1, shifts, employees, assignments)) {
                    return true;
                }
                assignments.remove(currentShift);
            }
        }
        return false;
    }
}
