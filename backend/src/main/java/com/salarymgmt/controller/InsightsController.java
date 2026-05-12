package com.salarymgmt.controller;

import com.salarymgmt.dto.CountrySalaryStats;
import com.salarymgmt.dto.DepartmentStats;
import com.salarymgmt.dto.GlobalSalaryStats;
import com.salarymgmt.dto.JobTitleSalaryStats;
import com.salarymgmt.service.InsightsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/insights")
public class InsightsController {

    private final InsightsService insightsService;

    public InsightsController(InsightsService insightsService) {
        this.insightsService = insightsService;
    }

    @GetMapping("/global")
    public ResponseEntity<GlobalSalaryStats> getGlobalStats() {
        return ResponseEntity.ok(insightsService.getGlobalSalaryStats());
    }

    @GetMapping("/salaries-by-country")
    public ResponseEntity<List<CountrySalaryStats>> getSalaryStatsByCountry() {
        return ResponseEntity.ok(insightsService.getSalaryStatsByCountry());
    }

    @GetMapping("/average-salary")
    public ResponseEntity<List<JobTitleSalaryStats>> getAverageSalaryByCountryAndJobTitle(
            @RequestParam(required = false) String country) {
        return ResponseEntity.ok(insightsService.getAverageSalaryByCountryAndJobTitle(country));
    }

    @GetMapping("/departments")
    public ResponseEntity<List<DepartmentStats>> getDepartmentStats() {
        return ResponseEntity.ok(insightsService.getDepartmentStats());
    }
}
