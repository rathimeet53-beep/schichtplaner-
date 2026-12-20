package de.mayano.schichtplaner.repository;

import de.mayano.schichtplaner.model.Availability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    List<Availability> findByEmployeeId(Long employeeId);
    void deleteByEmployeeId(Long employeeId);
}
