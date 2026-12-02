package com.stark.vms.payload;

import java.util.List;

public record DashboardResponse(VehicleMetrics vehicles, DocumentMetrics documents,
                                long maintenanceRecordsThisMonth, long drivers,
                                long assignedDrivers, long unreadNotifications,
                                List<MaintenanceResponse> recentMaintenance) {
    public record VehicleMetrics(long total, long active, long inactive, long underMaintenance) {}
    public record DocumentMetrics(long expired, long expiringSoon, long valid) {}
}
