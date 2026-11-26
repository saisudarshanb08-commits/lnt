package com.lnt.logistics.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "driver_id")
    private Long driverId;

    @NotBlank(message = "Driver code is required")
    @Size(max = 30, message = "Driver code cannot exceed 30 characters")
    @Column(name = "driver_code", nullable = false, unique = true, length = 30)
    private String driverCode;

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name cannot exceed 100 characters")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+]?[0-9\\-\\s]{8,20}$", message = "Phone number format is invalid")
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @NotBlank(message = "Licence number is required")
    @Size(max = 50, message = "Licence number cannot exceed 50 characters")
    @Column(name = "licence_number", nullable = false, unique = true, length = 50)
    private String licenceNumber;

    @NotBlank(message = "Availability status is required")
    @Column(name = "availability_status", nullable = false, length = 30)
    private String availabilityStatus = "AVAILABLE"; // AVAILABLE, ON_DUTY, INACTIVE

    public Driver() {
    }

    public Driver(Long driverId, String driverCode, String fullName, String phone, String licenceNumber, String availabilityStatus) {
        this.driverId = driverId;
        this.driverCode = driverCode;
        this.fullName = fullName;
        this.phone = phone;
        this.licenceNumber = licenceNumber;
        this.availabilityStatus = availabilityStatus;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public String getDriverCode() {
        return driverCode;
    }

    public void setDriverCode(String driverCode) {
        this.driverCode = driverCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLicenceNumber() {
        return licenceNumber;
    }

    public void setLicenceNumber(String licenceNumber) {
        this.licenceNumber = licenceNumber;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }
}
