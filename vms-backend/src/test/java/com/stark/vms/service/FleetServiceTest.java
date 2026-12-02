package com.stark.vms.service;

import com.stark.vms.entity.MaintenanceRecord;
import com.stark.vms.entity.Vehicle;
import com.stark.vms.payload.MaintenanceReportResponse;
import com.stark.vms.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FleetServiceTest {
    @Mock DriverRepository drivers;
    @Mock MaintenanceRepository maintenance;
    @Mock VehicleRepository vehicles;
    @Mock VehicleDocumentRepository documents;
    @Mock NotificationRepository notifications;
    @Mock AppUserRepository users;
    @InjectMocks FleetService service;

    @Test
    void maintenanceReportAggregatesMonthlyCosts() {
        Vehicle vehicle = mock(Vehicle.class);
        MaintenanceRecord january = record(vehicle, "2026-01-12", "1250.00");
        MaintenanceRecord february = record(vehicle, "2026-02-03", "750.00");
        when(maintenance.findByServiceDateBetweenOrderByServiceDateAsc(
                LocalDate.parse("2026-01-01"), LocalDate.parse("2026-02-28")))
                .thenReturn(List.of(january, february));

        MaintenanceReportResponse report = service.maintenanceReport(
                LocalDate.parse("2026-01-01"), LocalDate.parse("2026-02-28"));

        assertEquals(new BigDecimal("2000.00"), report.totalCost());
        assertEquals(2, report.totalRecords());
        assertEquals("2026-01", report.monthlyBreakdown().get(0).month());
        assertEquals("2026-02", report.monthlyBreakdown().get(1).month());
    }

    private MaintenanceRecord record(Vehicle vehicle, String date, String cost) {
        MaintenanceRecord record = new MaintenanceRecord();
        record.setVehicle(vehicle);
        record.setServiceDate(LocalDate.parse(date));
        record.setCost(new BigDecimal(cost));
        return record;
    }
}
