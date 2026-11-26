package com.lnt.logistics.service;

import com.lnt.logistics.dto.ShipmentRequest;
import com.lnt.logistics.dto.TimelineDTO;
import com.lnt.logistics.entity.*;
import com.lnt.logistics.exception.BusinessValidationException;
import com.lnt.logistics.exception.ResourceNotFoundException;
import com.lnt.logistics.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@Transactional
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final CustomerRepository customerRepository;
    private final DriverRepository driverRepository;
    private final HubRepository hubRepository;
    private final TrackingEventRepository trackingEventRepository;

    public ShipmentService(ShipmentRepository shipmentRepository,
                           CustomerRepository customerRepository,
                           DriverRepository driverRepository,
                           HubRepository hubRepository,
                           TrackingEventRepository trackingEventRepository) {
        this.shipmentRepository = shipmentRepository;
        this.customerRepository = customerRepository;
        this.driverRepository = driverRepository;
        this.hubRepository = hubRepository;
        this.trackingEventRepository = trackingEventRepository;
    }

    @Transactional(readOnly = true)
    public List<Shipment> getAllShipments(String query, String status) {
        if ((query != null && !query.trim().isEmpty()) || (status != null && !status.trim().isEmpty())) {
            String q = (query != null && !query.trim().isEmpty()) ? query.trim() : null;
            String s = (status != null && !status.trim().isEmpty()) ? status.trim() : null;
            return shipmentRepository.searchShipments(q, s);
        }
        return shipmentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Shipment getShipmentById(Long id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Shipment getShipmentByTrackingNumber(String trackingNumber) {
        return shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found with tracking number: " + trackingNumber));
    }

    public Shipment createShipment(ShipmentRequest request) {
        // Business Rule: Expected delivery date must not precede created date
        if (request.getExpectedDeliveryDate().isBefore(request.getCreatedDate())) {
            throw new BusinessValidationException("Expected delivery date (" + request.getExpectedDeliveryDate() +
                    ") cannot be earlier than creation date (" + request.getCreatedDate() + ").");
        }

        // Generate or validate tracking number
        String trackingNumber = request.getTrackingNumber();
        if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
            trackingNumber = generateTrackingNumber();
        } else {
            trackingNumber = trackingNumber.trim().toUpperCase();
            if (shipmentRepository.existsByTrackingNumber(trackingNumber)) {
                throw new BusinessValidationException("Tracking number '" + trackingNumber + "' already exists in system.");
            }
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.getCustomerId()));

        Hub originHub = hubRepository.findById(request.getOriginHubId())
                .orElseThrow(() -> new ResourceNotFoundException("Origin hub not found with ID: " + request.getOriginHubId()));

        Driver driver = null;
        if (request.getDriverId() != null) {
            driver = driverRepository.findById(request.getDriverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + request.getDriverId()));
            driver.setAvailabilityStatus("ON_DUTY");
            driverRepository.save(driver);
        }

        Shipment shipment = new Shipment();
        shipment.setTrackingNumber(trackingNumber);
        shipment.setCustomer(customer);
        shipment.setDriver(driver);
        shipment.setOriginHub(originHub);
        shipment.setDestinationAddress(request.getDestinationAddress());
        shipment.setDestinationCity(request.getDestinationCity());
        shipment.setCreatedDate(request.getCreatedDate());
        shipment.setExpectedDeliveryDate(request.getExpectedDeliveryDate());
        shipment.setShipmentStatus("BOOKED");
        shipment.setWeight(request.getWeight());

        Shipment savedShipment = shipmentRepository.save(shipment);

        // Auto-record initial BOOKED tracking event
        TrackingEvent initialEvent = new TrackingEvent();
        initialEvent.setShipment(savedShipment);
        initialEvent.setEventDateTime(LocalDateTime.now());
        initialEvent.setEventStatus("BOOKED");
        initialEvent.setHub(originHub);
        initialEvent.setRemarks("Shipment registered and booking manifest generated at origin hub " + originHub.getHubName());
        initialEvent.setUpdatedBy("System Dispatch Desk");
        trackingEventRepository.save(initialEvent);

        return savedShipment;
    }

    public Shipment updateShipment(Long id, ShipmentRequest request) {
        Shipment existing = getShipmentById(id);

        if (request.getExpectedDeliveryDate().isBefore(request.getCreatedDate())) {
            throw new BusinessValidationException("Expected delivery date cannot be before creation date.");
        }

        if (request.getCustomerId() != null) {
            Customer customer = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.getCustomerId()));
            existing.setCustomer(customer);
        }

        if (request.getOriginHubId() != null) {
            Hub originHub = hubRepository.findById(request.getOriginHubId())
                    .orElseThrow(() -> new ResourceNotFoundException("Origin hub not found with ID: " + request.getOriginHubId()));
            existing.setOriginHub(originHub);
        }

        if (request.getDriverId() != null) {
            Driver driver = driverRepository.findById(request.getDriverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + request.getDriverId()));
            existing.setDriver(driver);
        }

        existing.setDestinationAddress(request.getDestinationAddress());
        existing.setDestinationCity(request.getDestinationCity());
        existing.setCreatedDate(request.getCreatedDate());
        existing.setExpectedDeliveryDate(request.getExpectedDeliveryDate());
        existing.setWeight(request.getWeight());

        return shipmentRepository.save(existing);
    }

    public Shipment assignDriver(Long shipmentId, Long driverId) {
        Shipment shipment = getShipmentById(shipmentId);
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + driverId));

        shipment.setDriver(driver);
        driver.setAvailabilityStatus("ON_DUTY");
        driverRepository.save(driver);

        Shipment updated = shipmentRepository.save(shipment);

        // Append tracking event recording driver assignment
        TrackingEvent event = new TrackingEvent();
        event.setShipment(updated);
        event.setEventDateTime(LocalDateTime.now());
        event.setEventStatus(shipment.getShipmentStatus());
        event.setHub(shipment.getOriginHub());
        event.setRemarks("Driver assigned: " + driver.getFullName() + " (" + driver.getDriverCode() + ", Phone: " + driver.getPhone() + ")");
        event.setUpdatedBy("Dispatch Supervisor");
        trackingEventRepository.save(event);

        return updated;
    }

    public void deleteShipment(Long id) {
        Shipment shipment = getShipmentById(id);
        long eventCount = trackingEventRepository.countByShipmentShipmentId(id);

        // Business rule: Prevent deletion of shipments with tracking history
        if (eventCount > 1) {
            throw new BusinessValidationException("Cannot delete shipment " + shipment.getTrackingNumber() +
                    " because it contains active tracking history (" + eventCount + " milestone events recorded). Use status cancellation instead.");
        }

        // If only the initial registration event exists, delete it first then the shipment
        List<TrackingEvent> events = trackingEventRepository.findByShipmentShipmentIdOrderByEventDateTimeAscEventIdAsc(id);
        trackingEventRepository.deleteAll(events);
        shipmentRepository.delete(shipment);
    }

    @Transactional(readOnly = true)
    public TimelineDTO getShipmentTimeline(String trackingNumber) {
        Shipment shipment = getShipmentByTrackingNumber(trackingNumber);
        List<TrackingEvent> events = trackingEventRepository.findByShipmentTrackingNumberOrderByEventDateTimeAscEventIdAsc(trackingNumber);

        boolean overdue = isShipmentOverdue(shipment);
        int progress = calculateProgress(shipment.getShipmentStatus());

        return new TimelineDTO(shipment, events, overdue, progress, shipment.getShipmentStatus());
    }

    @Transactional(readOnly = true)
    public List<Shipment> getOverdueShipments() {
        return shipmentRepository.findOverdueShipments(LocalDate.now());
    }

    private boolean isShipmentOverdue(Shipment s) {
        return s.getExpectedDeliveryDate().isBefore(LocalDate.now()) &&
                !"DELIVERED".equalsIgnoreCase(s.getShipmentStatus()) &&
                !"CANCELLED".equalsIgnoreCase(s.getShipmentStatus());
    }

    private int calculateProgress(String status) {
        if (status == null) return 0;
        switch (status.toUpperCase()) {
            case "BOOKED": return 20;
            case "PICKED_UP": return 40;
            case "IN_TRANSIT": return 65;
            case "OUT_FOR_DELIVERY": return 85;
            case "DELIVERED": return 100;
            case "CANCELLED": return 0;
            default: return 10;
        }
    }

    private synchronized String generateTrackingNumber() {
        int year = LocalDate.now().getYear();
        String candidate;
        Random rnd = new Random();
        do {
            int seq = 1000 + rnd.nextInt(9000);
            candidate = "TRK-" + year + "-" + seq;
        } while (shipmentRepository.existsByTrackingNumber(candidate));
        return candidate;
    }
}
