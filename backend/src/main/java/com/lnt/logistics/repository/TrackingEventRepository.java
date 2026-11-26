package com.lnt.logistics.repository;

import com.lnt.logistics.entity.TrackingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrackingEventRepository extends JpaRepository<TrackingEvent, Long> {
    List<TrackingEvent> findByShipmentShipmentIdOrderByEventDateTimeAscEventIdAsc(Long shipmentId);
    List<TrackingEvent> findByShipmentTrackingNumberOrderByEventDateTimeAscEventIdAsc(String trackingNumber);
    long countByShipmentShipmentId(Long shipmentId);
    Optional<TrackingEvent> findFirstByShipmentShipmentIdOrderByEventDateTimeDescEventIdDesc(Long shipmentId);
}
