package de.mayano.schichtplaner.service;

import de.mayano.schichtplaner.domain.ShiftType;
import de.mayano.schichtplaner.model.Availability;
import de.mayano.schichtplaner.model.Employee;
import de.mayano.schichtplaner.model.ShiftAssignment;
import de.mayano.schichtplaner.repository.AvailabilityRepository;
import de.mayano.schichtplaner.repository.EmployeeRepository;
import de.mayano.schichtplaner.repository.ShiftAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

@Service
public class PlanService {

    public record AssignmentView(String dayOfWeek, String shiftType, Long employeeId, String employeeName) {}
    public record PlanResponse(LocalDate weekStart, List<AssignmentView> assignments, List<PayrollService.EmployeeSummary> summary) {}
    public record PlanResult(PlanResponse plan, String error) {}

    private record Slot(int day, DayOfWeek dayOfWeek, ShiftType type) {
        int start() { return day * 24 + startHour(type); }
        int end() { return start() + 8; }
        private static int startHour(ShiftType t) {
            return switch (t) {
                case EARLY -> 6;
                case LATE -> 14;
                case NIGHT -> 22;
            };
        }
    }

    private final EmployeeRepository employeeRepo;
    private final AvailabilityRepository availabilityRepo;
    private final ShiftAssignmentRepository assignmentRepo;
    private final PayrollService payrollService;

    public PlanService(EmployeeRepository employeeRepo,
                       AvailabilityRepository availabilityRepo,
                       ShiftAssignmentRepository assignmentRepo,
                       PayrollService payrollService) {
        this.employeeRepo = employeeRepo;
        this.availabilityRepo = availabilityRepo;
        this.assignmentRepo = assignmentRepo;
        this.payrollService = payrollService;
    }

    @Transactional
    public PlanResult generatePlan(LocalDate weekStart) {
        List<Employee> employees = employeeRepo.findAll();
        if (employees.isEmpty()) {
            return new PlanResult(null, "No employees found. Add at least 5 full-time employees (or equivalent) first.");
        }

        Map<Long, Set<String>> availableByEmp = new HashMap<>();
        for (Availability a : availabilityRepo.findAll()) {
            availableByEmp
                    .computeIfAbsent(a.getEmployee().getId(), k -> new HashSet<>())
                    .add(a.getDayOfWeek() + "_" + a.getShiftType());
        }

        List<Slot> slots = new ArrayList<>();
        DayOfWeek[] days = DayOfWeek.values();
        for (int d = 0; d < 7; d++) {
            for (ShiftType type : ShiftType.values()) {
                slots.add(new Slot(d, days[d], type));
            }
        }

        // 1. Capacity check with exact numbers
        int capacity = employees.stream().mapToInt(e -> e.getMaxWeeklyHours() / 8).sum();
        if (capacity < slots.size()) {
            return new PlanResult(null,
                    "Not enough capacity: 21 shifts are required, but your team can cover at most " + capacity + " shifts per week.");
        }

        // 2. Check if any single shift has zero available employees
        for (Slot s : slots) {
            boolean anyoneAvailable = employees.stream().anyMatch(e -> isAvailable(availableByEmp, e, s));
            if (!anyoneAvailable) {
                return new PlanResult(null,
                        "No employee is marked available for " + s.dayOfWeek() + " " + s.type() + " shift.");
            }
        }

        // Sort hardest shifts first
        slots.sort(Comparator.comparingLong(s ->
                employees.stream().filter(e -> isAvailable(availableByEmp, e, s)).count()
        ));

        Map<Slot, Employee> plan = new HashMap<>();
        Map<Long, Integer> hours = new HashMap<>();
        int[] steps = {0};

        if (!fill(0, slots, employees, availableByEmp, plan, hours, steps)) {
            return new PlanResult(null,
                    "Could not find a valid schedule that satisfies the 11-hour rest rule and max weekly hours. Try adding availability or another employee.");
        }

        assignmentRepo.deleteByWeekStart(weekStart);
        List<ShiftAssignment> saved = new ArrayList<>();
        for (var entry : plan.entrySet()) {
            Slot s = entry.getKey();
            saved.add(assignmentRepo.save(new ShiftAssignment(weekStart, s.dayOfWeek(), s.type(), entry.getValue())));
        }

        return new PlanResult(toResponse(weekStart, saved, employees), null);
    }

    public PlanResponse getPlan(LocalDate weekStart) {
        List<Employee> employees = employeeRepo.findAll();
        List<ShiftAssignment> assignments = assignmentRepo.findByWeekStart(weekStart);
        return toResponse(weekStart, assignments, employees);
    }

    private boolean fill(int index, List<Slot> slots, List<Employee> employees,
                         Map<Long, Set<String>> availableByEmp, Map<Slot, Employee> plan,
                         Map<Long, Integer> hours, int[] steps) {
        if (index == slots.size()) return true;
        if (++steps[0] > 1_000_000) return false;

        Slot slot = slots.get(index);
        for (Employee e : employees) {
            if (!canWork(e, slot, availableByEmp, plan, hours)) continue;

            plan.put(slot, e);
            hours.merge(e.getId(), 8, Integer::sum);

            if (fill(index + 1, slots, employees, availableByEmp, plan, hours, steps)) return true;

            plan.remove(slot);
            hours.merge(e.getId(), -8, Integer::sum);
        }
        return false;
    }

    private boolean canWork(Employee e, Slot s, Map<Long, Set<String>> availableByEmp,
                            Map<Slot, Employee> plan, Map<Long, Integer> hours) {
        if (!isAvailable(availableByEmp, e, s)) return false;
        if (hours.getOrDefault(e.getId(), 0) + 8 > e.getMaxWeeklyHours()) return false;

        for (var entry : plan.entrySet()) {
            if (!entry.getValue().getId().equals(e.getId())) continue;
            Slot other = entry.getKey();
            int gap = Math.max(s.start() - other.end(), other.start() - s.end());
            if (gap < 11) return false;
        }
        return true;
    }

    private boolean isAvailable(Map<Long, Set<String>> availableByEmp, Employee e, Slot s) {
        return availableByEmp.getOrDefault(e.getId(), Set.of())
                .contains(s.dayOfWeek() + "_" + s.type());
    }

    private PlanResponse toResponse(LocalDate weekStart, List<ShiftAssignment> assignments, List<Employee> employees) {
        List<AssignmentView> views = assignments.stream()
                .sorted(Comparator.comparing(ShiftAssignment::getDayOfWeek).thenComparing(ShiftAssignment::getShiftType))
                .map(a -> new AssignmentView(
                        a.getDayOfWeek().name(),
                        a.getShiftType().name(),
                        a.getEmployee().getId(),
                        a.getEmployee().getName()))
                .toList();
        return new PlanResponse(weekStart, views, payrollService.calculateSummaries(employees, assignments));
    }
}
