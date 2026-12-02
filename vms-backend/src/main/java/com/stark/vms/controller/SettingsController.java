package com.stark.vms.controller;

import com.stark.vms.payload.NotificationPreferencesRequest;
import com.stark.vms.payload.NotificationPreferencesResponse;
import com.stark.vms.service.FleetService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings/notifications")
@SecurityRequirement(name = "bearerAuth")
public class SettingsController {
    private final FleetService service;

    public SettingsController(FleetService service) {
        this.service = service;
    }

    @GetMapping
    public NotificationPreferencesResponse get(Authentication authentication) {
        return service.notificationPreferences(authentication.getName());
    }

    @PutMapping
    public NotificationPreferencesResponse update(
            Authentication authentication, @RequestBody NotificationPreferencesRequest request) {
        return service.updateNotificationPreferences(authentication.getName(), request);
    }
}
