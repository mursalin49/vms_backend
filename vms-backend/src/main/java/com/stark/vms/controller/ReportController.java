package com.stark.vms.controller;

import com.stark.vms.payload.MaintenanceReportResponse;
import com.stark.vms.service.FleetService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {
    private final FleetService service;

    public ReportController(FleetService service) {
        this.service = service;
    }

    @GetMapping("/maintenance-costs")
    public MaintenanceReportResponse maintenanceCosts(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.maintenanceReport(from, to);
    }
}
