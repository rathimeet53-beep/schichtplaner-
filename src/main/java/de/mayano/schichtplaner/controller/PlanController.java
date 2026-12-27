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
        PlanService.PlanResult result = planService.generatePlan(weekStart);
        if (result.error() != null) {
            return ResponseEntity.unprocessableEntity().body(Map.of("error", result.error()));
        }
        return ResponseEntity.ok(result.plan());
    }

    @GetMapping("/{weekStart}")
    public PlanService.PlanResponse getPlan(@PathVariable LocalDate weekStart) {
        return planService.getPlan(weekStart);
    }
}
