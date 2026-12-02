package com.stark.vms.controller;

import com.stark.vms.payload.DriverRequest;
import com.stark.vms.payload.DriverResponse;
import com.stark.vms.service.FleetService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@SecurityRequirement(name = "bearerAuth")
public class DriverController {
    private final FleetService service;

    public DriverController(FleetService service) {
        this.service = service;
    }

    @GetMapping
    public List<DriverResponse> list() {
        return service.drivers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DriverResponse create(@Valid @RequestBody DriverRequest request) {
        return service.createDriver(request);
    }

    @PutMapping("/{id}")
    public DriverResponse update(@PathVariable Long id, @Valid @RequestBody DriverRequest request) {
        return service.updateDriver(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteDriver(id);
    }
}
