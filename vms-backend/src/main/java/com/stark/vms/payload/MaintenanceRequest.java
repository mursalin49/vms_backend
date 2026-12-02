package com.stark.vms.payload;

import com.stark.vms.entity.MaintenanceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceRequest(
        @NotNull Long vehicleId,
        @NotNull MaintenanceType maintenanceType,
        @NotNull @DecimalMin(value = "0.0") BigDecimal cost,
        @NotBlank @Size(max = 160) String workshop,
        @NotNull LocalDate serviceDate,
        @Size(max = 2000) String notes) {}
