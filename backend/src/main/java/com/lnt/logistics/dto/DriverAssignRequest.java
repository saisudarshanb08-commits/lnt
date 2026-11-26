package com.lnt.logistics.dto;

import jakarta.validation.constraints.NotNull;

public class DriverAssignRequest {

    @NotNull(message = "Driver ID is required")
    private Long driverId;

    public DriverAssignRequest() {
    }

    public DriverAssignRequest(Long driverId) {
        this.driverId = driverId;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }
}
