package com.lnt.logistics.controller;

import com.lnt.logistics.dto.ApiResponse;
import com.lnt.logistics.dto.DriverAssignRequest;
import com.lnt.logistics.dto.ShipmentRequest;
import com.lnt.logistics.dto.TimelineDTO;
import com.lnt.logistics.entity.Shipment;
import com.lnt.logistics.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Shipment>>> getAllShipments(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status) {
        List<Shipment> list = shipmentService.getAllShipments(search, status);
        return ResponseEntity.ok(ApiResponse.ok("Shipments retrieved successfully", list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Shipment>> getShipmentById(@PathVariable("id") Long id) {
        Shipment shipment = shipmentService.getShipmentById(id);
        return ResponseEntity.ok(ApiResponse.ok("Shipment found", shipment));
    }

    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<ApiResponse<Shipment>> getShipmentByTrackingNumber(@PathVariable("trackingNumber") String trackingNumber) {
        Shipment shipment = shipmentService.getShipmentByTrackingNumber(trackingNumber);
        return ResponseEntity.ok(ApiResponse.ok("Shipment found", shipment));
    }

    @GetMapping("/{trackingNumber}/timeline")
    public ResponseEntity<ApiResponse<TimelineDTO>> getShipmentTimeline(@PathVariable("trackingNumber") String trackingNumber) {
        TimelineDTO timeline = shipmentService.getShipmentTimeline(trackingNumber);
        return ResponseEntity.ok(ApiResponse.ok("Tracking timeline retrieved successfully", timeline));
    }

    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<Shipment>>> getOverdueShipments() {
        List<Shipment> list = shipmentService.getOverdueShipments();
        return ResponseEntity.ok(ApiResponse.ok("Overdue shipments retrieved successfully", list));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Shipment>> createShipment(@Valid @RequestBody ShipmentRequest request) {
        Shipment created = shipmentService.createShipment(request);
        return new ResponseEntity<>(ApiResponse.ok("Shipment booked successfully", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Shipment>> updateShipment(@PathVariable("id") Long id, @Valid @RequestBody ShipmentRequest request) {
        Shipment updated = shipmentService.updateShipment(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Shipment updated successfully", updated));
    }

    @PostMapping("/{id}/assign-driver")
    public ResponseEntity<ApiResponse<Shipment>> assignDriver(
            @PathVariable("id") Long id,
            @Valid @RequestBody DriverAssignRequest request) {
        Shipment updated = shipmentService.assignDriver(id, request.getDriverId());
        return ResponseEntity.ok(ApiResponse.ok("Driver assigned to shipment successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteShipment(@PathVariable("id") Long id) {
        shipmentService.deleteShipment(id);
        return ResponseEntity.ok(ApiResponse.ok("Shipment deleted successfully", null));
    }
}
