package com.stark.vms.controller;

import com.stark.vms.payload.ProfileRequest;
import com.stark.vms.payload.ProfileResponse;
import com.stark.vms.service.FleetService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@SecurityRequirement(name = "bearerAuth")
public class ProfileController {
    private final FleetService service;

    public ProfileController(FleetService service) {
        this.service = service;
    }

    @GetMapping
    public ProfileResponse get(Authentication authentication) {
        return service.profile(authentication.getName());
    }

    @PutMapping
    public ProfileResponse update(Authentication authentication, @Valid @RequestBody ProfileRequest request) {
        return service.updateProfile(authentication.getName(), request);
    }
}
