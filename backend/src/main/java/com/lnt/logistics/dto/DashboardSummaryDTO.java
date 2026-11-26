package com.lnt.logistics.dto;

import com.lnt.logistics.entity.Shipment;

import java.util.List;

public class DashboardSummaryDTO {
    private long totalShipments;
    private long bookedCount;
    private long pickedUpCount;
    private long inTransitCount;
    private long outForDeliveryCount;
    private long deliveredCount;
    private long cancelledCount;
    private long overdueCount;

    private long totalCustomers;
    private long totalDrivers;
    private long availableDrivers;
    private long totalHubs;

    private List<Shipment> overdueShipments;
    private List<Shipment> recentShipments;

    public DashboardSummaryDTO() {
    }

    public long getTotalShipments() {
        return totalShipments;
    }

    public void setTotalShipments(long totalShipments) {
        this.totalShipments = totalShipments;
    }

    public long getBookedCount() {
        return bookedCount;
    }

    public void setBookedCount(long bookedCount) {
        this.bookedCount = bookedCount;
    }

    public long getPickedUpCount() {
        return pickedUpCount;
    }

    public void setPickedUpCount(long pickedUpCount) {
        this.pickedUpCount = pickedUpCount;
    }

    public long getInTransitCount() {
        return inTransitCount;
    }

    public void setInTransitCount(long inTransitCount) {
        this.inTransitCount = inTransitCount;
    }

    public long getOutForDeliveryCount() {
        return outForDeliveryCount;
    }

    public void setOutForDeliveryCount(long outForDeliveryCount) {
        this.outForDeliveryCount = outForDeliveryCount;
    }

    public long getDeliveredCount() {
        return deliveredCount;
    }

    public void setDeliveredCount(long deliveredCount) {
        this.deliveredCount = deliveredCount;
    }

    public long getCancelledCount() {
        return cancelledCount;
    }

    public void setCancelledCount(long cancelledCount) {
        this.cancelledCount = cancelledCount;
    }

    public long getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(long overdueCount) {
        this.overdueCount = overdueCount;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getTotalDrivers() {
        return totalDrivers;
    }

    public void setTotalDrivers(long totalDrivers) {
        this.totalDrivers = totalDrivers;
    }

    public long getAvailableDrivers() {
        return availableDrivers;
    }

    public void setAvailableDrivers(long availableDrivers) {
        this.availableDrivers = availableDrivers;
    }

    public long getTotalHubs() {
        return totalHubs;
    }

    public void setTotalHubs(long totalHubs) {
        this.totalHubs = totalHubs;
    }

    public List<Shipment> getOverdueShipments() {
        return overdueShipments;
    }

    public void setOverdueShipments(List<Shipment> overdueShipments) {
        this.overdueShipments = overdueShipments;
    }

    public List<Shipment> getRecentShipments() {
        return recentShipments;
    }

    public void setRecentShipments(List<Shipment> recentShipments) {
        this.recentShipments = recentShipments;
    }
}
