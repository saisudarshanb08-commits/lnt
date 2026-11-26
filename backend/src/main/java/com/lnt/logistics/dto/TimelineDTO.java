package com.lnt.logistics.dto;

import com.lnt.logistics.entity.Shipment;
import com.lnt.logistics.entity.TrackingEvent;

import java.util.List;

public class TimelineDTO {
    private Shipment shipment;
    private List<TrackingEvent> events;
    private boolean overdue;
    private int progressPercentage;
    private String currentStage;

    public TimelineDTO() {
    }

    public TimelineDTO(Shipment shipment, List<TrackingEvent> events, boolean overdue, int progressPercentage, String currentStage) {
        this.shipment = shipment;
        this.events = events;
        this.overdue = overdue;
        this.progressPercentage = progressPercentage;
        this.currentStage = currentStage;
    }

    public Shipment getShipment() {
        return shipment;
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }

    public List<TrackingEvent> getEvents() {
        return events;
    }

    public void setEvents(List<TrackingEvent> events) {
        this.events = events;
    }

    public boolean isOverdue() {
        return overdue;
    }

    public void setOverdue(boolean overdue) {
        this.overdue = overdue;
    }

    public int getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(int progressPercentage) {
        this.progressPercentage = progressPercentage;
    }

    public String getCurrentStage() {
        return currentStage;
    }

    public void setCurrentStage(String currentStage) {
        this.currentStage = currentStage;
    }
}
