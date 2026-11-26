package com.lnt.logistics.service;

import com.lnt.logistics.dto.DashboardSummaryDTO;
import com.lnt.logistics.entity.Shipment;
import com.lnt.logistics.repository.CustomerRepository;
import com.lnt.logistics.repository.DriverRepository;
import com.lnt.logistics.repository.HubRepository;
import com.lnt.logistics.repository.ShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ShipmentRepository shipmentRepository;
    private final CustomerRepository customerRepository;
    private final DriverRepository driverRepository;
    private final HubRepository hubRepository;

    public DashboardService(ShipmentRepository shipmentRepository,
                            CustomerRepository customerRepository,
                            DriverRepository driverRepository,
                            HubRepository hubRepository) {
        this.shipmentRepository = shipmentRepository;
        this.customerRepository = customerRepository;
        this.driverRepository = driverRepository;
        this.hubRepository = hubRepository;
    }

    public DashboardSummaryDTO getSummary() {
        LocalDate today = LocalDate.now();

        DashboardSummaryDTO dto = new DashboardSummaryDTO();
        dto.setTotalShipments(shipmentRepository.count());
        dto.setBookedCount(shipmentRepository.countByShipmentStatus("BOOKED"));
        dto.setPickedUpCount(shipmentRepository.countByShipmentStatus("PICKED_UP"));
        dto.setInTransitCount(shipmentRepository.countByShipmentStatus("IN_TRANSIT"));
        dto.setOutForDeliveryCount(shipmentRepository.countByShipmentStatus("OUT_FOR_DELIVERY"));
        dto.setDeliveredCount(shipmentRepository.countByShipmentStatus("DELIVERED"));
        dto.setCancelledCount(shipmentRepository.countByShipmentStatus("CANCELLED"));
        dto.setOverdueCount(shipmentRepository.countOverdueShipments(today));

        dto.setTotalCustomers(customerRepository.count());
        dto.setTotalDrivers(driverRepository.count());
        dto.setAvailableDrivers(driverRepository.findByAvailabilityStatus("AVAILABLE").size());
        dto.setTotalHubs(hubRepository.count());

        List<Shipment> overdue = shipmentRepository.findOverdueShipments(today);
        dto.setOverdueShipments(overdue);

        List<Shipment> recent = shipmentRepository.findTop5ByOrderByShipmentIdDesc();
        dto.setRecentShipments(recent);

        return dto;
    }
}
