package com.stark.vms.repository;
import com.stark.vms.entity.Vehicle;
import com.stark.vms.entity.VehicleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    boolean existsByVehicleNumberIgnoreCase(String vehicleNumber);
    boolean existsByVehicleNumberIgnoreCaseAndIdNot(String vehicleNumber, Long id);
    long countByStatus(VehicleStatus status);

    @Query("""
        select v from Vehicle v
        where (:query is null or
            lower(v.vehicleNumber) like lower(concat('%', :query, '%')) or
            lower(v.company) like lower(concat('%', :query, '%')) or
            lower(v.brand) like lower(concat('%', :query, '%')) or
            lower(v.model) like lower(concat('%', :query, '%')))
          and (:status is null or v.status = :status)
          and (:type is null or lower(v.type) = lower(:type))
          and (:company is null or lower(v.company) = lower(:company))
        """)
    Page<Vehicle> search(@Param("query") String query, @Param("status") VehicleStatus status,
                         @Param("type") String type, @Param("company") String company, Pageable pageable);
}
