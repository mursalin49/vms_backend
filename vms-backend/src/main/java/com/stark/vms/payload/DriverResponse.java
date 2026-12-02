package com.stark.vms.payload;

import com.stark.vms.entity.Driver;

public record DriverResponse(Long id, String name, String phone, String licenseNumber, String email,
                             Long assignedVehicleId, String assignedVehicleNumber) {
    public static DriverResponse from(Driver driver) {
        return new DriverResponse(driver.getId(), driver.getName(), driver.getPhone(),
                driver.getLicenseNumber(), driver.getEmail(),
                driver.getAssignedVehicle() == null ? null : driver.getAssignedVehicle().getId(),
                driver.getAssignedVehicle() == null ? null : driver.getAssignedVehicle().getVehicleNumber());
    }
}
