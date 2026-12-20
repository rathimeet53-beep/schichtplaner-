package de.mayano.schichtplaner.repository;

import de.mayano.schichtplaner.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
