package de.mayano.schichtplaner.solver;

import de.mayano.schichtplaner.domain.Employee;
import de.mayano.schichtplaner.domain.Shift;
import de.mayano.schichtplaner.domain.ShiftType;

import java.time.DayOfWeek;
import java.util.Map;

public class ScheduleValidator {

    /**
     * Checks if assigning `employee` to `shift` violates any hard constraint
     * given the current partial assignments.
     */
    public boolean canAssign(Employee employee, Shift shift, Map<Shift, Employee> currentAssignments) {
        // 1. Qualification check
        if (!employee.canWork(shift.type())) {
            return false;
        }

        int currentHours = 0;
        for (Map.Entry<Shift, Employee> entry : currentAssignments.entrySet()) {
            if (!entry.getValue().equals(employee)) {
                continue;
            }
            Shift assigned = entry.getKey();

            // 2. Max one shift per day
            if (assigned.day() == shift.day()) {
                return false;
            }

            // 3. Rest rule: no EARLY shift the day after a NIGHT shift
            if (isConsecutive(assigned.day(), shift.day())
                    && assigned.type() == ShiftType.NIGHT
                    && shift.type() == ShiftType.EARLY) {
                return false;
            }
            if (isConsecutive(shift.day(), assigned.day())
                    && shift.type() == ShiftType.NIGHT
                    && assigned.type() == ShiftType.EARLY) {
                return false;
            }

            currentHours += assigned.durationHours();
        }

        // 4. Weekly max hours check
        return currentHours + shift.durationHours() <= employee.maxHoursPerWeek();
    }

    private boolean isConsecutive(DayOfWeek first, DayOfWeek second) {
        return first.getValue() + 1 == second.getValue();
    }
}
