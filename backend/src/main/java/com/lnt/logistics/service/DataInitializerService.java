package com.lnt.logistics.service;

import com.lnt.logistics.entity.*;
import com.lnt.logistics.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializerService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializerService.class);

    private final CustomerRepository customerRepository;
    private final DriverRepository driverRepository;
    private final HubRepository hubRepository;
    private final ShipmentRepository shipmentRepository;
    private final TrackingEventRepository trackingEventRepository;

    public DataInitializerService(CustomerRepository customerRepository,
                                  DriverRepository driverRepository,
                                  HubRepository hubRepository,
                                  ShipmentRepository shipmentRepository,
                                  TrackingEventRepository trackingEventRepository) {
        this.customerRepository = customerRepository;
        this.driverRepository = driverRepository;
        this.hubRepository = hubRepository;
        this.shipmentRepository = shipmentRepository;
        this.trackingEventRepository = trackingEventRepository;
    }

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0) {
            log.info("Database already initialized. Skipping sample data seed.");
            return;
        }

        log.info("Starting initial seed data population for Logistics Tracking System...");

        // 1. Customers
        Customer c1 = customerRepository.save(new Customer(null, "CUST-1001", "L&T Heavy Civil Infrastructure", "+91-9876543210", "civil.logistics@larsentoubro.com", "CORPORATE"));
        Customer c2 = customerRepository.save(new Customer(null, "CUST-1002", "UltraTech Concrete Supplies", "+91-9876543211", "dispatch@ultratech.com", "CORPORATE"));
        Customer c3 = customerRepository.save(new Customer(null, "CUST-1003", "Metro Rail Engineering Corp", "+91-9876543212", "materials@metrorail.gov.in", "GOVERNMENT"));
        Customer c4 = customerRepository.save(new Customer(null, "CUST-1004", "Apex Fasteners & Steel Traders", "+91-9876543213", "sales@apexfasteners.in", "WHOLESALE"));
        Customer c5 = customerRepository.save(new Customer(null, "CUST-1005", "Rajesh Buildcon Private Ltd", "+91-9876543214", "rajesh@buildcon.org", "RETAIL"));

        // 2. Drivers
        Driver d1 = driverRepository.save(new Driver(null, "DRV-2001", "Ramesh Kumar Verma", "+91-9123456701", "MH-02-2015-0098471", "AVAILABLE"));
        Driver d2 = driverRepository.save(new Driver(null, "DRV-2002", "Suresh Babu Nair", "+91-9123456702", "TN-09-2017-0043128", "ON_DUTY"));
        Driver d3 = driverRepository.save(new Driver(null, "DRV-2003", "Vikramjeet Singh", "+91-9123456703", "DL-04-2018-0081290", "ON_DUTY"));
        Driver d4 = driverRepository.save(new Driver(null, "DRV-2004", "Anand Mohan Patil", "+91-9123456704", "KA-05-2019-0034562", "AVAILABLE"));
        Driver d5 = driverRepository.save(new Driver(null, "DRV-2005", "Manish Sharma", "+91-9123456705", "WB-01-2020-0012984", "INACTIVE"));

        // 3. Hubs
        Hub h1 = hubRepository.save(new Hub(null, "HUB-3001", "Mumbai Central Logistics Hub", "Mumbai", "Plot 44, MIDC Industrial Area, Andheri East", "+91-22-28491001"));
        Hub h2 = hubRepository.save(new Hub(null, "HUB-3002", "Chennai South Distribution Center", "Chennai", "Guindy Industrial Estate, Road No 7", "+91-44-22501002"));
        Hub h3 = hubRepository.save(new Hub(null, "HUB-3003", "Delhi NCR Regional Hub", "Gurugram", "Sector 37, Pace City II", "+91-124-4901003"));
        Hub h4 = hubRepository.save(new Hub(null, "HUB-3004", "Bengaluru Electronic City Hub", "Bengaluru", "Phase 1, Hosur Main Road", "+91-80-28521004"));
        Hub h5 = hubRepository.save(new Hub(null, "HUB-3005", "Kolkata Port Terminal Hub", "Kolkata", "Taratala Transport Depot", "+91-33-24011005"));

        // 4. Shipments
        LocalDate today = LocalDate.now();

        // Shipment 1: DELIVERED
        Shipment s1 = shipmentRepository.save(new Shipment(null, "TRK-2026-0001", c1, d1, h1,
                "Site 12, Coastal Road Project, Worli Sea Face", "Mumbai",
                today.minusDays(10), today.minusDays(7), "DELIVERED", new BigDecimal("1250.50")));

        // Shipment 2: IN_TRANSIT (On schedule)
        Shipment s2 = shipmentRepository.save(new Shipment(null, "TRK-2026-0002", c2, d2, h2,
                "Metro Pillar 148, OMR Expressway", "Chennai",
                today.minusDays(2), today.plusDays(2), "IN_TRANSIT", new BigDecimal("3400.00")));

        // Shipment 3: OUT_FOR_DELIVERY
        Shipment s3 = shipmentRepository.save(new Shipment(null, "TRK-2026-0003", c3, d3, h3,
                "Cyber Park, Sector 62", "Noida",
                today.minusDays(3), today.plusDays(1), "OUT_FOR_DELIVERY", new BigDecimal("820.75")));

        // Shipment 4: BOOKED
        Shipment s4 = shipmentRepository.save(new Shipment(null, "TRK-2026-0004", c4, null, h4,
                "Whitefield Tech Zone, Block B", "Bengaluru",
                today, today.plusDays(4), "BOOKED", new BigDecimal("450.00")));

        // Shipment 5: OVERDUE (In transit, past expected date)
        Shipment s5 = shipmentRepository.save(new Shipment(null, "TRK-2026-0005", c1, d2, h1,
                "L&T Special Bridge Site, Thane Creek", "Navi Mumbai",
                today.minusDays(8), today.minusDays(4), "IN_TRANSIT", new BigDecimal("2100.00")));

        // Shipment 6: OVERDUE (Picked up, past expected date)
        Shipment s6 = shipmentRepository.save(new Shipment(null, "TRK-2026-0006", c5, d4, h5,
                "Howrah Industrial Complex, Shed 9", "Howrah",
                today.minusDays(7), today.minusDays(3), "PICKED_UP", new BigDecimal("670.25")));

        // 5. Tracking Events
        // Timeline for Shipment 1
        trackingEventRepository.save(new TrackingEvent(null, s1, LocalDateTime.now().minusDays(10).withHour(9).withMinute(30), "BOOKED", h1, "Consignment booked and manifest prepared", "Admin S. Sharma"));
        trackingEventRepository.save(new TrackingEvent(null, s1, LocalDateTime.now().minusDays(10).withHour(14).withMinute(0), "PICKED_UP", h1, "Cargo picked up from supplier yard by Driver Ramesh", "Dispatch Coord R. Patil"));
        trackingEventRepository.save(new TrackingEvent(null, s1, LocalDateTime.now().minusDays(9).withHour(8).withMinute(15), "IN_TRANSIT", h1, "Dispatched on primary transit corridor NH48", "Hub Supv K. Rao"));
        trackingEventRepository.save(new TrackingEvent(null, s1, LocalDateTime.now().minusDays(8).withHour(11).withMinute(45), "OUT_FOR_DELIVERY", h1, "Loaded onto final delivery vehicle for project site", "Delivery Coord A. Joshi"));
        trackingEventRepository.save(new TrackingEvent(null, s1, LocalDateTime.now().minusDays(7).withHour(16).withMinute(30), "DELIVERED", h1, "Delivered and signed by Site Engineer Mr. Kulkarni", "Driver Ramesh Verma"));

        // Timeline for Shipment 2
        trackingEventRepository.save(new TrackingEvent(null, s2, LocalDateTime.now().minusDays(2).withHour(10).withMinute(0), "BOOKED", h2, "Consignment registered for scheduled batch", "Operator M. Sundaram"));
        trackingEventRepository.save(new TrackingEvent(null, s2, LocalDateTime.now().minusDays(2).withHour(16).withMinute(30), "PICKED_UP", h2, "Precast concrete components loaded", "Driver Suresh Nair"));
        trackingEventRepository.save(new TrackingEvent(null, s2, LocalDateTime.now().minusDays(1).withHour(9).withMinute(0), "IN_TRANSIT", h2, "Vehicle crossed toll plaza en route to project site", "Hub Supv N. Pillai"));

        // Timeline for Shipment 3
        trackingEventRepository.save(new TrackingEvent(null, s3, LocalDateTime.now().minusDays(3).withHour(11).withMinute(20), "BOOKED", h3, "Booking confirmed under Priority clearance pass", "Admin P. Gupta"));
        trackingEventRepository.save(new TrackingEvent(null, s3, LocalDateTime.now().minusDays(2).withHour(10).withMinute(15), "PICKED_UP", h3, "Structural brackets verified and handed over", "Dispatch Coord T. Yadav"));
        trackingEventRepository.save(new TrackingEvent(null, s3, LocalDateTime.now().minusDays(1).withHour(15).withMinute(40), "IN_TRANSIT", h3, "Transit through Regional sorting corridor", "Hub Supv H. Singh"));
        trackingEventRepository.save(new TrackingEvent(null, s3, LocalDateTime.now().withHour(8).withMinute(30), "OUT_FOR_DELIVERY", h3, "Out on delivery truck DL-01-AB-1234", "Delivery Supv V. Sharma"));

        // Timeline for Shipment 4
        trackingEventRepository.save(new TrackingEvent(null, s4, LocalDateTime.now().withHour(14).withMinute(10), "BOOKED", h4, "Initial consignment booked; awaiting driver assignment", "Desk Operator S. Murthy"));

        // Timeline for Shipment 5 (Overdue)
        trackingEventRepository.save(new TrackingEvent(null, s5, LocalDateTime.now().minusDays(8).withHour(10).withMinute(0), "BOOKED", h1, "Bridge reinforcement steel consignment booked", "Admin S. Sharma"));
        trackingEventRepository.save(new TrackingEvent(null, s5, LocalDateTime.now().minusDays(7).withHour(12).withMinute(30), "PICKED_UP", h1, "Trailer loaded at Yard 4", "Driver Suresh Nair"));
        trackingEventRepository.save(new TrackingEvent(null, s5, LocalDateTime.now().minusDays(6).withHour(7).withMinute(0), "IN_TRANSIT", h1, "Heavy transit delayed due to road permit clearance check", "Transit Controller D. More"));

        // Timeline for Shipment 6 (Overdue)
        trackingEventRepository.save(new TrackingEvent(null, s6, LocalDateTime.now().minusDays(7).withHour(15).withMinute(0), "BOOKED", h5, "Commercial hardware fasteners recorded", "Operator B. Banerjee"));
        trackingEventRepository.save(new TrackingEvent(null, s6, LocalDateTime.now().minusDays(6).withHour(11).withMinute(0), "PICKED_UP", h5, "Picked up from port warehouse; waiting custom clearance", "Driver Anand Patil"));

        log.info("Sample seed data population complete! 5 customers, 5 drivers, 5 hubs, 6 shipments, 16 events ready.");
    }
}
