package com.stark.vms.payload;

import com.stark.vms.entity.MaintenanceRecord;
import com.stark.vms.entity.MaintenanceType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceResponse(Long id, Long vehicleId, String vehicleNumber,
                                  MaintenanceType maintenanceType, BigDecimal cost,
                                  String workshop, LocalDate serviceDate, String notes) {
    public static MaintenanceResponse from(MaintenanceRecord record) {
        return new MaintenanceResponse(record.getId(), record.getVehicle().getId(),
                record.getVehicle().getVehicleNumber(), record.getMaintenanceType(),
                record.getCost(), record.getWorkshop(), record.getServiceDate(), record.getNotes());
    }
}
