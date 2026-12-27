package de.mayano.schichtplaner.repository;

import de.mayano.schichtplaner.model.ShiftAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ShiftAssignmentRepository extends JpaRepository<ShiftAssignment, Long> {
    List<ShiftAssignment> findByWeekStart(LocalDate weekStart);
    void deleteByWeekStart(LocalDate weekStart);
    void deleteByEmployeeId(Long employeeId);
}
