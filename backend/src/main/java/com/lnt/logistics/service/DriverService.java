package com.lnt.logistics.service;

import com.lnt.logistics.entity.Driver;
import com.lnt.logistics.exception.BusinessValidationException;
import com.lnt.logistics.exception.ResourceNotFoundException;
import com.lnt.logistics.repository.DriverRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DriverService {

    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @Transactional(readOnly = true)
    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Driver getDriverById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Driver getDriverByCode(String code) {
        return driverRepository.findByDriverCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with code: " + code));
    }

    public Driver createDriver(Driver driver) {
        if (driverRepository.existsByDriverCode(driver.getDriverCode())) {
            throw new BusinessValidationException("Driver with code '" + driver.getDriverCode() + "' already exists.");
        }
        if (driverRepository.existsByLicenceNumber(driver.getLicenceNumber())) {
            throw new BusinessValidationException("Driver with licence number '" + driver.getLicenceNumber() + "' already exists.");
        }
        return driverRepository.save(driver);
    }

    public Driver updateDriver(Long id, Driver updated) {
        Driver existing = getDriverById(id);
        if (!existing.getDriverCode().equalsIgnoreCase(updated.getDriverCode()) &&
                driverRepository.existsByDriverCode(updated.getDriverCode())) {
            throw new BusinessValidationException("Driver code '" + updated.getDriverCode() + "' is already in use.");
        }
        if (!existing.getLicenceNumber().equalsIgnoreCase(updated.getLicenceNumber()) &&
                driverRepository.existsByLicenceNumber(updated.getLicenceNumber())) {
            throw new BusinessValidationException("Licence number '" + updated.getLicenceNumber() + "' is already in use.");
        }
        existing.setDriverCode(updated.getDriverCode());
        existing.setFullName(updated.getFullName());
        existing.setPhone(updated.getPhone());
        existing.setLicenceNumber(updated.getLicenceNumber());
        existing.setAvailabilityStatus(updated.getAvailabilityStatus());
        return driverRepository.save(existing);
    }

    public void deleteDriver(Long id) {
        Driver driver = getDriverById(id);
        try {
            driverRepository.delete(driver);
        } catch (Exception e) {
            throw new BusinessValidationException("Cannot delete driver ID " + id + " because shipments reference this driver. Consider updating status to INACTIVE.");
        }
    }

    @Transactional(readOnly = true)
    public List<Driver> getAvailableDrivers() {
        return driverRepository.findByAvailabilityStatus("AVAILABLE");
    }

    @Transactional(readOnly = true)
    public List<Driver> searchDrivers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return driverRepository.findAll();
        }
        return driverRepository.findByFullNameContainingIgnoreCaseOrDriverCodeContainingIgnoreCase(query, query);
    }
}
