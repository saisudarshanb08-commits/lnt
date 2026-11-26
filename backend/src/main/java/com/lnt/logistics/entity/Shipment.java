package com.lnt.logistics.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "shipments")
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shipment_id")
    private Long shipmentId;

    @NotBlank(message = "Tracking number is required")
    @Size(max = 40, message = "Tracking number cannot exceed 40 characters")
    @Column(name = "tracking_number", nullable = false, unique = true, length = 40)
    private String trackingNumber;

    @NotNull(message = "Customer is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "driver_id", nullable = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Driver driver;

    @NotNull(message = "Origin hub is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "origin_hub_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Hub originHub;

    @NotBlank(message = "Destination address is required")
    @Size(max = 255, message = "Destination address cannot exceed 255 characters")
    @Column(name = "destination_address", nullable = false, length = 255)
    private String destinationAddress;

    @NotBlank(message = "Destination city is required")
    @Size(max = 60, message = "Destination city cannot exceed 60 characters")
    @Column(name = "destination_city", nullable = false, length = 60)
    private String destinationCity;

    @NotNull(message = "Created date is required")
    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;

    @NotNull(message = "Expected delivery date is required")
    @Column(name = "expected_delivery_date", nullable = false)
    private LocalDate expectedDeliveryDate;

    @NotBlank(message = "Shipment status is required")
    @Column(name = "shipment_status", nullable = false, length = 30)
    private String shipmentStatus = "BOOKED";

    @NotNull(message = "Weight is required")
    @DecimalMin(value = "0.01", message = "Weight must be greater than zero")
    @Column(name = "weight", nullable = false, precision = 10, scale = 2)
    private BigDecimal weight;

    public Shipment() {
    }

    public Shipment(Long shipmentId, String trackingNumber, Customer customer, Driver driver, Hub originHub,
                    String destinationAddress, String destinationCity, LocalDate createdDate,
                    LocalDate expectedDeliveryDate, String shipmentStatus, BigDecimal weight) {
        this.shipmentId = shipmentId;
        this.trackingNumber = trackingNumber;
        this.customer = customer;
        this.driver = driver;
        this.originHub = originHub;
        this.destinationAddress = destinationAddress;
        this.destinationCity = destinationCity;
        this.createdDate = createdDate;
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.shipmentStatus = shipmentStatus;
        this.weight = weight;
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(Long shipmentId) {
        this.shipmentId = shipmentId;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public Hub getOriginHub() {
        return originHub;
    }

    public void setOriginHub(Hub originHub) {
        this.originHub = originHub;
    }

    public String getDestinationAddress() {
        return destinationAddress;
    }

    public void setDestinationAddress(String destinationAddress) {
        this.destinationAddress = destinationAddress;
    }

    public String getDestinationCity() {
        return destinationCity;
    }

    public void setDestinationCity(String destinationCity) {
        this.destinationCity = destinationCity;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDate getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    public void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    public String getShipmentStatus() {
        return shipmentStatus;
    }

    public void setShipmentStatus(String shipmentStatus) {
        this.shipmentStatus = shipmentStatus;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }
}
