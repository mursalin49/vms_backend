package com.stark.vms.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DriverRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 40) String phone,
        @NotBlank @Size(max = 80) String licenseNumber,
        @Size(max = 255) String email,
        Long assignedVehicleId) {}
