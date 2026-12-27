package de.mayano.schichtplaner.controller;

import de.mayano.schichtplaner.domain.ShiftType;
import de.mayano.schichtplaner.model.Availability;
import de.mayano.schichtplaner.model.Employee;
import de.mayano.schichtplaner.model.FullTimeEmployee;
import de.mayano.schichtplaner.model.PartTimeEmployee;
import de.mayano.schichtplaner.repository.AvailabilityRepository;
import de.mayano.schichtplaner.repository.EmployeeRepository;
import de.mayano.schichtplaner.repository.ShiftAssignmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    public record CreateEmployeeRequest(String name, String type, int maxWeeklyHours, Double monthlySalary, Double hourlyRate) {}
    public record AvailabilitySlot(String dayOfWeek, String shiftType) {}
    public record EmployeeView(Long id, String name, String type, int maxWeeklyHours, Double monthlySalary, Double hourlyRate, List<AvailabilitySlot> availability) {}

    private final EmployeeRepository employeeRepo;
    private final AvailabilityRepository availabilityRepo;
    private final ShiftAssignmentRepository assignmentRepo;

    public EmployeeController(EmployeeRepository employeeRepo,
                              AvailabilityRepository availabilityRepo,
                              ShiftAssignmentRepository assignmentRepo) {
        this.employeeRepo = employeeRepo;
        this.availabilityRepo = availabilityRepo;
        this.assignmentRepo = assignmentRepo;
    }

    @GetMapping
    public List<EmployeeView> listEmployees() {
        return employeeRepo.findAll().stream().map(this::toView).toList();
    }

    @PostMapping
    public ResponseEntity<EmployeeView> addEmployee(@RequestBody CreateEmployeeRequest req) {
        Employee employee;
        if ("FULL_TIME".equalsIgnoreCase(req.type())) {
            employee = new FullTimeEmployee(req.name(), req.maxWeeklyHours(), req.monthlySalary());
        } else if ("PART_TIME".equalsIgnoreCase(req.type())) {
            employee = new PartTimeEmployee(req.name(), req.maxWeeklyHours(), req.hourlyRate());
        } else {
            return ResponseEntity.badRequest().build();
        }
        Employee saved = employeeRepo.save(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(toView(saved));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        if (!employeeRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        assignmentRepo.deleteByEmployeeId(id);
        availabilityRepo.deleteByEmployeeId(id);
        employeeRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/availability")
    @Transactional
    public ResponseEntity<List<AvailabilitySlot>> setAvailability(@PathVariable Long id, @RequestBody List<AvailabilitySlot> slots) {
        Employee employee = employeeRepo.findById(id).orElse(null);
        if (employee == null) {
            return ResponseEntity.notFound().build();
        }
        availabilityRepo.deleteByEmployeeId(id);
        for (AvailabilitySlot slot : slots) {
            availabilityRepo.save(new Availability(
                    employee,
                    DayOfWeek.valueOf(slot.dayOfWeek().toUpperCase()),
                    ShiftType.valueOf(slot.shiftType().toUpperCase())
            ));
        }
        return ResponseEntity.ok(slots);
    }

    private EmployeeView toView(Employee e) {
        String type = (e instanceof FullTimeEmployee) ? "FULL_TIME" : "PART_TIME";
        Double salary = (e instanceof FullTimeEmployee ft) ? ft.getMonthlySalary() : null;
        Double rate = (e instanceof PartTimeEmployee pt) ? pt.getHourlyRate() : null;
        List<AvailabilitySlot> slots = availabilityRepo.findByEmployeeId(e.getId()).stream()
                .map(a -> new AvailabilitySlot(a.getDayOfWeek().name(), a.getShiftType().name()))
                .toList();
        return new EmployeeView(e.getId(), e.getName(), type, e.getMaxWeeklyHours(), salary, rate, slots);
    }
}
