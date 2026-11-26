package com.lnt.logistics.repository;

import com.lnt.logistics.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByDriverCode(String driverCode);
    boolean existsByDriverCode(String driverCode);
    boolean existsByLicenceNumber(String licenceNumber);
    List<Driver> findByAvailabilityStatus(String status);
    List<Driver> findByFullNameContainingIgnoreCaseOrDriverCodeContainingIgnoreCase(String name, String code);
}
