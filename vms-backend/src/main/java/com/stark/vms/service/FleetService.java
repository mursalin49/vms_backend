package com.stark.vms.service;

import com.stark.vms.entity.*;
import com.stark.vms.exception.NotFoundException;
import com.stark.vms.payload.*;
import com.stark.vms.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FleetService {
    private final DriverRepository drivers;
    private final MaintenanceRepository maintenance;
    private final VehicleRepository vehicles;
    private final VehicleDocumentRepository documents;
    private final NotificationRepository notifications;
    private final AppUserRepository users;

    public FleetService(DriverRepository drivers, MaintenanceRepository maintenance,
                        VehicleRepository vehicles, VehicleDocumentRepository documents,
                        NotificationRepository notifications, AppUserRepository users) {
        this.drivers = drivers;
        this.maintenance = maintenance;
        this.vehicles = vehicles;
        this.documents = documents;
        this.notifications = notifications;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> drivers() {
        return drivers.findAllByOrderByIdAsc().stream().map(DriverResponse::from).toList();
    }

    @Transactional
    public DriverResponse createDriver(DriverRequest request) {
        String license = normalize(request.licenseNumber());
        if (drivers.existsByLicenseNumberIgnoreCase(license)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Driver license number already exists");
        }
        Driver driver = new Driver();
        apply(driver, request, license);
        return DriverResponse.from(drivers.save(driver));
    }

    @Transactional
    public DriverResponse updateDriver(Long id, DriverRequest request) {
        Driver driver = findDriver(id);
        String license = normalize(request.licenseNumber());
        if (drivers.existsByLicenseNumberIgnoreCaseAndIdNot(license, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Driver license number already exists");
        }
        apply(driver, request, license);
        return DriverResponse.from(drivers.save(driver));
    }

    @Transactional
    public void deleteDriver(Long id) {
        drivers.delete(findDriver(id));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> maintenance(Long vehicleId) {
        List<MaintenanceRecord> records;
        if (vehicleId == null) {
            records = maintenance.findAllByOrderByServiceDateDescIdDesc();
        } else {
            if (!vehicles.existsById(vehicleId)) throw new NotFoundException("Vehicle not found: " + vehicleId);
            records = maintenance.findByVehicle_IdOrderByServiceDateDescIdDesc(vehicleId);
        }
        return records.stream().map(MaintenanceResponse::from).toList();
    }

    @Transactional
    public MaintenanceResponse addMaintenance(MaintenanceRequest request) {
        Vehicle vehicle = vehicles.findById(request.vehicleId())
                .orElseThrow(() -> new NotFoundException("Vehicle not found: " + request.vehicleId()));
        MaintenanceRecord record = new MaintenanceRecord();
        record.setVehicle(vehicle);
        record.setMaintenanceType(request.maintenanceType());
        record.setCost(request.cost());
        record.setWorkshop(request.workshop().trim());
        record.setServiceDate(request.serviceDate());
        record.setNotes(request.notes() == null ? null : request.notes().trim());
        MaintenanceRecord saved = maintenance.save(record);
        if (users.findAll().stream().anyMatch(AppUser::isMaintenanceNotifications)) {
            notifications.save(new AppNotification("MAINTENANCE", "Maintenance record added",
                    request.maintenanceType() + " recorded for " + vehicle.getVehicleNumber(),
                    "/api/maintenance?vehicleId=" + vehicle.getId()));
        }
        return MaintenanceResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        long expired = documents.countByExpiryDateBefore(today);
        long expiring = documents.countByExpiryDateBetween(today, today.plusDays(30));
        long documentCount = documents.count();
        return new DashboardResponse(
                new DashboardResponse.VehicleMetrics(vehicles.count(),
                        vehicles.countByStatus(VehicleStatus.ACTIVE),
                        vehicles.countByStatus(VehicleStatus.INACTIVE),
                        vehicles.countByStatus(VehicleStatus.MAINTENANCE)),
                new DashboardResponse.DocumentMetrics(expired, expiring,
                        Math.max(0, documentCount - expired - expiring)),
                maintenance.countByServiceDateBetween(monthStart, today),
                drivers.count(), drivers.countByAssignedVehicleIsNotNull(),
                notifications.countByReadFalse(),
                maintenance.findTop5ByOrderByServiceDateDescIdDesc().stream()
                        .map(MaintenanceResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public MaintenanceReportResponse maintenanceReport(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid from and to dates are required");
        }
        List<MaintenanceRecord> records = maintenance.findByServiceDateBetweenOrderByServiceDateAsc(from, to);
        Map<YearMonth, BigDecimal> totals = new LinkedHashMap<>();
        Map<YearMonth, Long> counts = new LinkedHashMap<>();
        BigDecimal totalCost = BigDecimal.ZERO;
        for (MaintenanceRecord record : records) {
            YearMonth month = YearMonth.from(record.getServiceDate());
            totals.merge(month, record.getCost(), BigDecimal::add);
            counts.merge(month, 1L, Long::sum);
            totalCost = totalCost.add(record.getCost());
        }
        List<MonthlyMaintenanceReport> monthly = totals.entrySet().stream()
                .map(entry -> new MonthlyMaintenanceReport(entry.getKey().toString(), entry.getValue(),
                        counts.get(entry.getKey())))
                .toList();
        return new MaintenanceReportResponse(totalCost, records.size(), monthly);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> notifications() {
        return notifications.findTop50ByOrderByCreatedAtDesc().stream()
                .map(NotificationResponse::from).toList();
    }

    @Transactional
    public NotificationResponse markNotificationRead(Long id) {
        AppNotification notification = notifications.findById(id)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + id));
        notification.setRead(true);
        return NotificationResponse.from(notifications.save(notification));
    }

    @Transactional
    public void markAllNotificationsRead() {
        notifications.findAll().forEach(notification -> notification.setRead(true));
    }

    @Transactional(readOnly = true)
    public ProfileResponse profile(String email) {
        return ProfileResponse.from(findUser(email));
    }

    @Transactional
    public ProfileResponse updateProfile(String email, ProfileRequest request) {
        AppUser user = findUser(email);
        user.setDisplayName(request.displayName().trim());
        return ProfileResponse.from(users.save(user));
    }

    @Transactional(readOnly = true)
    public NotificationPreferencesResponse notificationPreferences(String email) {
        return NotificationPreferencesResponse.from(findUser(email));
    }

    @Transactional
    public NotificationPreferencesResponse updateNotificationPreferences(
            String email, NotificationPreferencesRequest request) {
        AppUser user = findUser(email);
        user.setDocumentNotifications(request.documentNotifications());
        user.setMaintenanceNotifications(request.maintenanceNotifications());
        user.setSystemNotifications(request.systemNotifications());
        return NotificationPreferencesResponse.from(users.save(user));
    }

    private Driver findDriver(Long id) {
        return drivers.findById(id).orElseThrow(() -> new NotFoundException("Driver not found: " + id));
    }

    private AppUser findUser(String email) {
        return users.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));
    }

    private void apply(Driver driver, DriverRequest request, String license) {
        driver.setName(request.name().trim());
        driver.setPhone(request.phone().trim());
        driver.setLicenseNumber(license);
        driver.setEmail(request.email() == null || request.email().isBlank() ? null : request.email().trim());
        driver.setAssignedVehicle(request.assignedVehicleId() == null ? null :
                vehicles.findById(request.assignedVehicleId())
                        .orElseThrow(() -> new NotFoundException("Vehicle not found: " + request.assignedVehicleId())));
    }

    private String normalize(String value) {
        return value.trim().toUpperCase();
    }
}
