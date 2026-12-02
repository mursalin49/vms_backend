package com.stark.vms.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "drivers", uniqueConstraints = @UniqueConstraint(columnNames = "license_number"))
public class Driver {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 120) private String name;
    @Column(nullable = false, length = 40) private String phone;
    @Column(name = "license_number", nullable = false, length = 80) private String licenseNumber;
    @Column(length = 255) private String email;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle assignedVehicle;

    public Driver() {}

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Vehicle getAssignedVehicle() { return assignedVehicle; }
    public void setAssignedVehicle(Vehicle assignedVehicle) { this.assignedVehicle = assignedVehicle; }
}
