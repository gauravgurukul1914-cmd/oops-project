package com.campus.esports.controller;

import com.campus.esports.dto.ArchitectureMetricsResponse;
import com.campus.esports.dto.DashboardSummaryResponse;
import com.campus.esports.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing live KPI summaries and polymorphic OOP architecture metrics.
 */
@RestController
@RequestMapping("/api")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Constructs the dashboard controller.
     *
     * @param dashboardService dashboard aggregation service
     */
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Returns live KPI summary cards for the dashboard overview.
     *
     * @return dashboard KPI metrics
     */
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }

    /**
     * Returns live polymorphic runtime counts for the OOP Architecture Explorer tab.
     *
     * @return architecture metrics DTO
     */
    @GetMapping("/architecture")
    public ResponseEntity<ArchitectureMetricsResponse> getArchitectureMetrics() {
        return ResponseEntity.ok(dashboardService.getArchitectureMetrics());
    }
}
