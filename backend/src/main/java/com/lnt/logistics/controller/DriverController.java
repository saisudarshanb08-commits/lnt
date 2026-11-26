package com.lnt.logistics.controller;

import com.lnt.logistics.dto.ApiResponse;
import com.lnt.logistics.entity.Driver;
import com.lnt.logistics.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Driver>>> getAllDrivers(@RequestParam(value = "search", required = false) String search) {
        List<Driver> list = driverService.searchDrivers(search);
        return ResponseEntity.ok(ApiResponse.ok("Drivers retrieved successfully", list));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<Driver>>> getAvailableDrivers() {
        List<Driver> list = driverService.getAvailableDrivers();
        return ResponseEntity.ok(ApiResponse.ok("Available drivers retrieved", list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Driver>> getDriverById(@PathVariable("id") Long id) {
        Driver driver = driverService.getDriverById(id);
        return ResponseEntity.ok(ApiResponse.ok("Driver found", driver));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Driver>> createDriver(@Valid @RequestBody Driver driver) {
        Driver created = driverService.createDriver(driver);
        return new ResponseEntity<>(ApiResponse.ok("Driver registered successfully", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Driver>> updateDriver(@PathVariable("id") Long id, @Valid @RequestBody Driver driver) {
        Driver updated = driverService.updateDriver(id, driver);
        return ResponseEntity.ok(ApiResponse.ok("Driver updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDriver(@PathVariable("id") Long id) {
        driverService.deleteDriver(id);
        return ResponseEntity.ok(ApiResponse.ok("Driver deleted successfully", null));
    }
}
