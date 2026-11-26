package com.lnt.logistics;

import com.lnt.logistics.dto.ShipmentRequest;
import com.lnt.logistics.dto.TrackingEventRequest;
import com.lnt.logistics.entity.Customer;
import com.lnt.logistics.entity.Hub;
import com.lnt.logistics.entity.Shipment;
import com.lnt.logistics.entity.TrackingEvent;
import com.lnt.logistics.exception.BusinessValidationException;
import com.lnt.logistics.service.CustomerService;
import com.lnt.logistics.service.HubService;
import com.lnt.logistics.service.ShipmentService;
import com.lnt.logistics.service.TrackingEventService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("h2")
class LogisticsApplicationTests {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private HubService hubService;

    @Autowired
    private ShipmentService shipmentService;

    @Autowired
    private TrackingEventService trackingEventService;

    @Test
    @DisplayName("Context loads successfully")
    void contextLoads() {
        assertNotNull(customerService);
        assertNotNull(shipmentService);
    }

    @Test
    @DisplayName("Test Customer Registration and Duplicate Code Prevention")
    void testCustomerOperations() {
        Customer c = new Customer();
        c.setCustomerCode("CUST-TEST-99");
        c.setName("Test Construction Infra");
        c.setPhone("+91-9876500000");
        c.setEmail("test@infra.com");
        c.setCustomerType("CORPORATE");

        Customer saved = customerService.createCustomer(c);
        assertNotNull(saved.getCustomerId());

        // Attempt duplicate code
        Customer dup = new Customer();
        dup.setCustomerCode("CUST-TEST-99");
        dup.setName("Duplicate Customer");
        dup.setPhone("+91-9876500001");
        dup.setEmail("dup@infra.com");
        dup.setCustomerType("RETAIL");

        assertThrows(BusinessValidationException.class, () -> customerService.createCustomer(dup));
    }

    @Test
    @DisplayName("Test Shipment Date Validation - Expected Date Before Created Date Fails")
    void testShipmentDateValidation() {
        List<Customer> customers = customerService.getAllCustomers();
        List<Hub> hubs = hubService.getAllHubs();
        assertFalse(customers.isEmpty());
        assertFalse(hubs.isEmpty());

        ShipmentRequest req = new ShipmentRequest();
        req.setTrackingNumber("TRK-TEST-INVALID");
        req.setCustomerId(customers.get(0).getCustomerId());
        req.setOriginHubId(hubs.get(0).getHubId());
        req.setDestinationAddress("Test Site 1");
        req.setDestinationCity("Mumbai");
        req.setCreatedDate(LocalDate.now());
        req.setExpectedDeliveryDate(LocalDate.now().minusDays(2)); // INVALID: past date
        req.setWeight(new BigDecimal("150.00"));

        assertThrows(BusinessValidationException.class, () -> shipmentService.createShipment(req));
    }

    @Test
    @DisplayName("Test Tracking Event Append Synchronizes Shipment Current Status")
    void testTrackingEventStatusSync() {
        List<Customer> customers = customerService.getAllCustomers();
        List<Hub> hubs = hubService.getAllHubs();

        ShipmentRequest req = new ShipmentRequest();
        req.setTrackingNumber("TRK-SYNC-001");
        req.setCustomerId(customers.get(0).getCustomerId());
        req.setOriginHubId(hubs.get(0).getHubId());
        req.setDestinationAddress("Site 45, Airport Expressway");
        req.setDestinationCity("Chennai");
        req.setCreatedDate(LocalDate.now());
        req.setExpectedDeliveryDate(LocalDate.now().plusDays(3));
        req.setWeight(new BigDecimal("500.00"));

        Shipment created = shipmentService.createShipment(req);
        assertEquals("BOOKED", created.getShipmentStatus());

        // Append PICKED_UP event
        TrackingEventRequest ev1 = new TrackingEventRequest();
        ev1.setShipmentId(created.getShipmentId());
        ev1.setEventStatus("PICKED_UP");
        ev1.setHubId(hubs.get(0).getHubId());
        ev1.setRemarks("Consignment picked up from fabrication yard");
        ev1.setUpdatedBy("Dispatcher A");

        TrackingEvent savedEv = trackingEventService.appendEvent(ev1);
        assertNotNull(savedEv.getEventId());

        Shipment refetched = shipmentService.getShipmentById(created.getShipmentId());
        assertEquals("PICKED_UP", refetched.getShipmentStatus(), "Shipment status must sync with newest event!");
    }
}
