package com.lnt.logistics.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "hubs")
public class Hub {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hub_id")
    private Long hubId;

    @NotBlank(message = "Hub code is required")
    @Size(max = 30, message = "Hub code cannot exceed 30 characters")
    @Column(name = "hub_code", nullable = false, unique = true, length = 30)
    private String hubCode;

    @NotBlank(message = "Hub name is required")
    @Size(max = 100, message = "Hub name cannot exceed 100 characters")
    @Column(name = "hub_name", nullable = false, length = 100)
    private String hubName;

    @NotBlank(message = "City is required")
    @Size(max = 60, message = "City cannot exceed 60 characters")
    @Column(name = "city", nullable = false, length = 60)
    private String city;

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address cannot exceed 255 characters")
    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @NotBlank(message = "Contact number is required")
    @Size(max = 20, message = "Contact number cannot exceed 20 characters")
    @Column(name = "contact_number", nullable = false, length = 20)
    private String contactNumber;

    public Hub() {
    }

    public Hub(Long hubId, String hubCode, String hubName, String city, String address, String contactNumber) {
        this.hubId = hubId;
        this.hubCode = hubCode;
        this.hubName = hubName;
        this.city = city;
        this.address = address;
        this.contactNumber = contactNumber;
    }

    public Long getHubId() {
        return hubId;
    }

    public void setHubId(Long hubId) {
        this.hubId = hubId;
    }

    public String getHubCode() {
        return hubCode;
    }

    public void setHubCode(String hubCode) {
        this.hubCode = hubCode;
    }

    public String getHubName() {
        return hubName;
    }

    public void setHubName(String hubName) {
        this.hubName = hubName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }
}
