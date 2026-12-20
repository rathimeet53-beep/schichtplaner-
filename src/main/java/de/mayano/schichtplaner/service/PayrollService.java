package de.mayano.schichtplaner.service;

import de.mayano.schichtplaner.model.Employee;
import de.mayano.schichtplaner.model.ShiftAssignment;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PayrollService {

    public record EmployeeSummary(Long employeeId, String name, String type, int hours, double pay) {}

    public List<EmployeeSummary> calculateSummaries(List<Employee> employees, List<ShiftAssignment> assignments) {
        Map<Long, Integer> hoursByEmployee = new HashMap<>();
        for (ShiftAssignment a : assignments) {
            hoursByEmployee.merge(a.getEmployee().getId(), 8, Integer::sum);
        }

        List<EmployeeSummary> summaries = new ArrayList<>();
        for (Employee e : employees) {
            int hours = hoursByEmployee.getOrDefault(e.getId(), 0);
            String type = e.getClass().getSimpleName().replace("Employee", "").toUpperCase();
            summaries.add(new EmployeeSummary(e.getId(), e.getName(), type, hours, e.calculatePay(hours)));
        }
        return summaries;
    }
}
