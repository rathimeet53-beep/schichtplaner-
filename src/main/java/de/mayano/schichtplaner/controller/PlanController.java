package de.mayano.schichtplaner.controller;

import de.mayano.schichtplaner.service.PlanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @PostMapping("/{weekStart}/generate")
    public ResponseEntity<?> generatePlan(@PathVariable LocalDate weekStart) {
        return planService.generatePlan(weekStart)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.unprocessableEntity()
                        .body(Map.of("error", "No valid plan possible with the current employees and availability.")));
    }

    @GetMapping("/{weekStart}")
    public PlanService.PlanResponse getPlan(@PathVariable LocalDate weekStart) {
        return planService.getPlan(weekStart);
    }
}
