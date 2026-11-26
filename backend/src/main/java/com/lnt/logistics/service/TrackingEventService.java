package com.lnt.logistics.service;

import com.lnt.logistics.dto.TrackingEventRequest;
import com.lnt.logistics.entity.Driver;
import com.lnt.logistics.entity.Hub;
import com.lnt.logistics.entity.Shipment;
import com.lnt.logistics.entity.TrackingEvent;
import com.lnt.logistics.exception.BusinessValidationException;
import com.lnt.logistics.exception.ResourceNotFoundException;
import com.lnt.logistics.repository.DriverRepository;
import com.lnt.logistics.repository.HubRepository;
import com.lnt.logistics.repository.ShipmentRepository;
import com.lnt.logistics.repository.TrackingEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class TrackingEventService {

    private static final List<String> VALID_STATUSES = Arrays.asList(
            "BOOKED", "PICKED_UP", "IN_TRANSIT", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"
    );

    private final TrackingEventRepository trackingEventRepository;
    private final ShipmentRepository shipmentRepository;
    private final HubRepository hubRepository;
    private final DriverRepository driverRepository;

    public TrackingEventService(TrackingEventRepository trackingEventRepository,
                                ShipmentRepository shipmentRepository,
                                HubRepository hubRepository,
                                DriverRepository driverRepository) {
        this.trackingEventRepository = trackingEventRepository;
        this.shipmentRepository = shipmentRepository;
        this.hubRepository = hubRepository;
        this.driverRepository = driverRepository;
    }

    @Transactional(readOnly = true)
    public List<TrackingEvent> getAllEvents() {
        return trackingEventRepository.findAll();
    }

    @Transactional(readOnly = true)
    public TrackingEvent getEventById(Long id) {
        return trackingEventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking event not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<TrackingEvent> getEventsByShipmentId(Long shipmentId) {
        return trackingEventRepository.findByShipmentShipmentIdOrderByEventDateTimeAscEventIdAsc(shipmentId);
    }

    public TrackingEvent appendEvent(TrackingEventRequest request) {
        String normalizedStatus = request.getEventStatus().trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw new BusinessValidationException("Invalid event status: " + request.getEventStatus() +
                    ". Must be one of: " + VALID_STATUSES);
        }

        Shipment shipment = shipmentRepository.findById(request.getShipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found with ID: " + request.getShipmentId()));

        Hub hub = null;
        if (request.getHubId() != null) {
            hub = hubRepository.findById(request.getHubId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hub not found with ID: " + request.getHubId()));
        }

        TrackingEvent event = new TrackingEvent();
        event.setShipment(shipment);
        event.setEventDateTime(request.getEventDateTime() != null ? request.getEventDateTime() : LocalDateTime.now());
        event.setEventStatus(normalizedStatus);
        event.setHub(hub != null ? hub : shipment.getOriginHub());
        event.setRemarks(request.getRemarks());
        event.setUpdatedBy(request.getUpdatedBy());

        TrackingEvent savedEvent = trackingEventRepository.save(event);

        // Synchronize shipment's current status with latest milestone
        shipment.setShipmentStatus(normalizedStatus);

        // If delivered or cancelled, release assigned driver back to AVAILABLE
        if (("DELIVERED".equals(normalizedStatus) || "CANCELLED".equals(normalizedStatus)) && shipment.getDriver() != null) {
            Driver driver = shipment.getDriver();
            driver.setAvailabilityStatus("AVAILABLE");
            driverRepository.save(driver);
        }

        shipmentRepository.save(shipment);
        return savedEvent;
    }

    public TrackingEvent updateEvent(Long id, TrackingEventRequest request) {
        TrackingEvent existing = getEventById(id);

        if (request.getRemarks() == null || request.getRemarks().trim().length() < 5) {
            throw new BusinessValidationException("Remarks explaining the correction reason are required (minimum 5 characters).");
        }

        String normalizedStatus = request.getEventStatus().trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw new BusinessValidationException("Invalid event status: " + request.getEventStatus());
        }

        existing.setEventStatus(normalizedStatus);
        existing.setRemarks("[CORRECTION] " + request.getRemarks());
        existing.setUpdatedBy(request.getUpdatedBy());
        if (request.getEventDateTime() != null) {
            existing.setEventDateTime(request.getEventDateTime());
        }

        if (request.getHubId() != null) {
            Hub hub = hubRepository.findById(request.getHubId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hub not found with ID: " + request.getHubId()));
            existing.setHub(hub);
        }

        TrackingEvent updated = trackingEventRepository.save(existing);

        // Sync shipment with the latest event
        Shipment shipment = existing.getShipment();
        trackingEventRepository.findFirstByShipmentShipmentIdOrderByEventDateTimeDescEventIdDesc(shipment.getShipmentId())
                .ifPresent(latest -> {
                    shipment.setShipmentStatus(latest.getEventStatus());
                    shipmentRepository.save(shipment);
                });

        return updated;
    }

    public void deleteEvent(Long id) {
        // Business rule: Tracking events are normally append-only; restrict accidental purge
        TrackingEvent event = getEventById(id);
        long count = trackingEventRepository.countByShipmentShipmentId(event.getShipment().getShipmentId());
        if (count <= 1) {
            throw new BusinessValidationException("Cannot delete the only tracking event of a shipment. Cancel or update the shipment instead.");
        }
        Shipment shipment = event.getShipment();
        trackingEventRepository.delete(event);

        // Resync status to newest remaining event
        trackingEventRepository.findFirstByShipmentShipmentIdOrderByEventDateTimeDescEventIdDesc(shipment.getShipmentId())
                .ifPresent(latest -> {
                    shipment.setShipmentStatus(latest.getEventStatus());
                    shipmentRepository.save(shipment);
                });
    }
}
