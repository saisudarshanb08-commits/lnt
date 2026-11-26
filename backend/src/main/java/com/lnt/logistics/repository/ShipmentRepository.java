package com.lnt.logistics.repository;

import com.lnt.logistics.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    Optional<Shipment> findByTrackingNumber(String trackingNumber);
    boolean existsByTrackingNumber(String trackingNumber);
    List<Shipment> findByShipmentStatus(String status);

    @Query("SELECT s FROM Shipment s WHERE s.expectedDeliveryDate < :currentDate AND s.shipmentStatus NOT IN ('DELIVERED', 'CANCELLED') ORDER BY s.expectedDeliveryDate ASC")
    List<Shipment> findOverdueShipments(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT s FROM Shipment s WHERE " +
           "(:query IS NULL OR LOWER(s.trackingNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(s.destinationCity) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(s.customer.name) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:status IS NULL OR s.shipmentStatus = :status) " +
           "ORDER BY s.shipmentId DESC")
    List<Shipment> searchShipments(@Param("query") String query, @Param("status") String status);

    long countByShipmentStatus(String shipmentStatus);

    @Query("SELECT COUNT(s) FROM Shipment s WHERE s.expectedDeliveryDate < :currentDate AND s.shipmentStatus NOT IN ('DELIVERED', 'CANCELLED')")
    long countOverdueShipments(@Param("currentDate") LocalDate currentDate);

    List<Shipment> findTop5ByOrderByShipmentIdDesc();
}
