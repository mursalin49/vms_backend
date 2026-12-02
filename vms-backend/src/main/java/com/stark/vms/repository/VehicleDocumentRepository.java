package com.stark.vms.repository;

import com.stark.vms.entity.VehicleDocument;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface VehicleDocumentRepository extends JpaRepository<VehicleDocument, Long> {
    boolean existsByVehicle_Id(Long vehicleId);

    @EntityGraph(attributePaths = "vehicle")
    List<VehicleDocument> findAllByOrderByExpiryDateAsc();

    @EntityGraph(attributePaths = "vehicle")
    List<VehicleDocument> findByVehicle_IdOrderByExpiryDateAsc(Long vehicleId);

    @EntityGraph(attributePaths = "vehicle")
    List<VehicleDocument> findByExpiryDateLessThanEqualOrderByExpiryDateAsc(LocalDate end);

    long countByExpiryDateBefore(LocalDate date);
    long countByExpiryDateBetween(LocalDate start, LocalDate end);
}
