package de.mayano.schichtplaner.solver;

import de.mayano.schichtplaner.domain.Employee;
import de.mayano.schichtplaner.domain.EmployeeRole;
import de.mayano.schichtplaner.domain.Shift;
import de.mayano.schichtplaner.domain.ShiftType;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SchedulerTest {

    private final BacktrackingScheduler scheduler = new BacktrackingScheduler();

    @Test
    void solvesValidScheduleRespectingHoursAndRestRule() {
        Employee alice = new Employee("e1", "Alice", EmployeeRole.FULL_TIME, 16,
                Set.of(ShiftType.EARLY, ShiftType.LATE, ShiftType.NIGHT));
        Employee bob = new Employee("e2", "Bob", EmployeeRole.WERKSTUDENT, 16,
                Set.of(ShiftType.EARLY, ShiftType.LATE));

        List<Shift> shifts = List.of(
                new Shift("s1", DayOfWeek.MONDAY, ShiftType.NIGHT),
                new Shift("s2", DayOfWeek.TUESDAY, ShiftType.EARLY),
                new Shift("s3", DayOfWeek.TUESDAY, ShiftType.LATE)
        );

        Optional<Schedule> result = scheduler.solve(shifts, List.of(alice, bob));
        assertTrue(result.isPresent());

        Schedule schedule = result.get();
        // Alice works Monday NIGHT, so she cannot work Tuesday EARLY
        assertEquals(alice, schedule.assignments().get(shifts.get(0)));
        assertEquals(bob, schedule.assignments().get(shifts.get(1)));
        assertTrue(schedule.totalHoursFor(alice) <= 16);
        assertTrue(schedule.totalHoursFor(bob) <= 16);
    }

    @Test
    void returnsEmptyWhenNoSolutionExists() {
        Employee alice = new Employee("e1", "Alice", EmployeeRole.WERKSTUDENT, 8,
                Set.of(ShiftType.EARLY));

        List<Shift> shifts = List.of(
                new Shift("s1", DayOfWeek.MONDAY, ShiftType.EARLY),
                new Shift("s2", DayOfWeek.TUESDAY, ShiftType.EARLY)
        );

        Optional<Schedule> result = scheduler.solve(shifts, List.of(alice));
        assertTrue(result.isEmpty());
    }
}
