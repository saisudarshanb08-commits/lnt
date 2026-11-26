package com.lnt.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class TrackingEventRequest {

    @NotNull(message = "Shipment ID is required")
    private Long shipmentId;

    private LocalDateTime eventDateTime; // Defaults to now if null

    @NotBlank(message = "Event status is required")
    private String eventStatus; // BOOKED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED

    private Long hubId; // Optional

    @NotBlank(message = "Remarks are required")
    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    private String remarks;

    @NotBlank(message = "Updated by user/role is required")
    @Size(max = 80, message = "Updated by cannot exceed 80 characters")
    private String updatedBy;

    public TrackingEventRequest() {
    }

    public Long getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(Long shipmentId) {
        this.shipmentId = shipmentId;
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

    public Long getHubId() {
        return hubId;
    }

    public void setHubId(Long hubId) {
        this.hubId = hubId;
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
