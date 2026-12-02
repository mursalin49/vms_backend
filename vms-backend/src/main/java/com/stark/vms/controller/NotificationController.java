package com.stark.vms.controller;

import com.stark.vms.payload.NotificationResponse;
import com.stark.vms.service.FleetService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {
    private final FleetService service;

    public NotificationController(FleetService service) {
        this.service = service;
    }

    @GetMapping
    public List<NotificationResponse> list() {
        return service.notifications();
    }

    @PutMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id) {
        return service.markNotificationRead(id);
    }

    @PutMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllRead() {
        service.markAllNotificationsRead();
    }
}
