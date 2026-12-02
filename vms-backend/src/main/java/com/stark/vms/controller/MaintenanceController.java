package com.stark.vms.controller;

import com.stark.vms.payload.MaintenanceRequest;
import com.stark.vms.payload.MaintenanceResponse;
import com.stark.vms.service.FleetService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@SecurityRequirement(name = "bearerAuth")
public class MaintenanceController {
    private final FleetService service;

    public MaintenanceController(FleetService service) {
        this.service = service;
    }

    @GetMapping
    public List<MaintenanceResponse> list(@RequestParam(required = false) Long vehicleId) {
        return service.maintenance(vehicleId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceResponse create(@Valid @RequestBody MaintenanceRequest request) {
        return service.addMaintenance(request);
    }
}
