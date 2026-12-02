package com.stark.vms.repository;

import com.stark.vms.entity.MaintenanceRecord;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceRepository extends JpaRepository<MaintenanceRecord, Long> {
    @EntityGraph(attributePaths = "vehicle")
    List<MaintenanceRecord> findAllByOrderByServiceDateDescIdDesc();

    @EntityGraph(attributePaths = "vehicle")
    List<MaintenanceRecord> findByVehicle_IdOrderByServiceDateDescIdDesc(Long vehicleId);

    @EntityGraph(attributePaths = "vehicle")
    List<MaintenanceRecord> findByServiceDateBetweenOrderByServiceDateAsc(LocalDate start, LocalDate end);

    List<MaintenanceRecord> findTop5ByOrderByServiceDateDescIdDesc();
    long countByServiceDateBetween(LocalDate start, LocalDate end);
}
