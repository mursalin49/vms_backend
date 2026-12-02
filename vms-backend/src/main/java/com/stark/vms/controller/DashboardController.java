package com.stark.vms.controller;

import com.stark.vms.payload.DashboardResponse;
import com.stark.vms.service.FleetService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {
    private final FleetService service;

    public DashboardController(FleetService service) {
        this.service = service;
    }

    @GetMapping
    public DashboardResponse dashboard() {
        return service.dashboard();
    }
}
