package com.lnt.logistics.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "tracking_events")
public class TrackingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    @NotNull(message = "Shipment is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "shipment_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Shipment shipment;

    @NotNull(message = "Event date and time is required")
    @Column(name = "event_date_time", nullable = false)
    private LocalDateTime eventDateTime;

    @NotBlank(message = "Event status is required")
    @Column(name = "event_status", nullable = false, length = 30)
    private String eventStatus;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hub_id", nullable = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Hub hub;

    @NotBlank(message = "Remarks are required")
    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    @Column(name = "remarks", nullable = false, length = 255)
    private String remarks;

    @NotBlank(message = "Updated by is required")
    @Size(max = 80, message = "Updated by cannot exceed 80 characters")
    @Column(name = "updated_by", nullable = false, length = 80)
    private String updatedBy;

    public TrackingEvent() {
    }

    public TrackingEvent(Long eventId, Shipment shipment, LocalDateTime eventDateTime, String eventStatus, Hub hub, String remarks, String updatedBy) {
        this.eventId = eventId;
        this.shipment = shipment;
        this.eventDateTime = eventDateTime;
        this.eventStatus = eventStatus;
        this.hub = hub;
        this.remarks = remarks;
        this.updatedBy = updatedBy;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Shipment getShipment() {
        return shipment;
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }

    public LocalDateTime getEventDateTime() {
        return eventDateTime;
    }

    public void setEventDateTime(LocalDateTime eventDateTime) {
        this.eventDateTime = eventDateTime;
    }

    public String getEventStatus() {
        return eventStatus;
    }

    public void setEventStatus(String eventStatus) {
        this.eventStatus = eventStatus;
    }

    public Hub getHub() {
        return hub;
    }

    public void setHub(Hub hub) {
        this.hub = hub;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
}
