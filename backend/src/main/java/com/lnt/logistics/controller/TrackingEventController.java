package com.lnt.logistics.controller;

import com.lnt.logistics.dto.ApiResponse;
import com.lnt.logistics.dto.TrackingEventRequest;
import com.lnt.logistics.entity.TrackingEvent;
import com.lnt.logistics.service.TrackingEventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tracking-events")
public class TrackingEventController {

    private final TrackingEventService trackingEventService;

    public TrackingEventController(TrackingEventService trackingEventService) {
        this.trackingEventService = trackingEventService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TrackingEvent>>> getAllEvents(@RequestParam(value = "shipmentId", required = false) Long shipmentId) {
        List<TrackingEvent> list;
        if (shipmentId != null) {
            list = trackingEventService.getEventsByShipmentId(shipmentId);
        } else {
            list = trackingEventService.getAllEvents();
        }
        return ResponseEntity.ok(ApiResponse.ok("Tracking events retrieved successfully", list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TrackingEvent>> getEventById(@PathVariable("id") Long id) {
        TrackingEvent event = trackingEventService.getEventById(id);
        return ResponseEntity.ok(ApiResponse.ok("Tracking event found", event));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TrackingEvent>> appendEvent(@Valid @RequestBody TrackingEventRequest request) {
        TrackingEvent created = trackingEventService.appendEvent(request);
        return new ResponseEntity<>(ApiResponse.ok("Tracking milestone recorded and shipment status updated", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TrackingEvent>> updateEvent(@PathVariable("id") Long id, @Valid @RequestBody TrackingEventRequest request) {
        TrackingEvent updated = trackingEventService.updateEvent(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Tracking event corrected successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(@PathVariable("id") Long id) {
        trackingEventService.deleteEvent(id);
        return ResponseEntity.ok(ApiResponse.ok("Tracking event removed", null));
    }
}
