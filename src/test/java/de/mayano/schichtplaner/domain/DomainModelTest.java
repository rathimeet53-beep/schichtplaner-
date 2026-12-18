package de.mayano.schichtplaner.domain;

import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DomainModelTest {

    @Test
    void shiftTypeDurationsAreEightHours() {
        assertEquals(8, ShiftType.EARLY.getDurationHours());
        assertEquals(8, ShiftType.LATE.getDurationHours());
        assertEquals(8, ShiftType.NIGHT.getDurationHours());
    }

    @Test
    void employeeCanWorkOnlyQualifiedShifts() {
        Employee emp = new Employee("e1", "Alex", EmployeeRole.WERKSTUDENT, 20, Set.of(ShiftType.EARLY, ShiftType.LATE));
        assertTrue(emp.canWork(ShiftType.EARLY));
        assertFalse(emp.canWork(ShiftType.NIGHT));
    }

    @Test
    void invalidEmployeeThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Employee("e1", "Alex", EmployeeRole.FULL_TIME, 0, Set.of(ShiftType.EARLY)));
        assertThrows(IllegalArgumentException.class, () ->
                new Employee("e1", "Alex", EmployeeRole.FULL_TIME, 40, Set.of()));
    }

    @Test
    void shiftDurationMatchesType() {
        Shift shift = new Shift("s1", DayOfWeek.MONDAY, ShiftType.NIGHT);
        assertEquals(8, shift.durationHours());
    }
}