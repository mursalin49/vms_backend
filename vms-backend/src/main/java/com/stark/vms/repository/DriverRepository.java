package com.stark.vms.repository;

import com.stark.vms.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);
    boolean existsByLicenseNumberIgnoreCaseAndIdNot(String licenseNumber, Long id);
    List<Driver> findAllByOrderByIdAsc();
    long countByAssignedVehicleIsNotNull();
}
