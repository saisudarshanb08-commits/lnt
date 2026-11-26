package com.lnt.logistics.controller;

import com.lnt.logistics.dto.ApiResponse;
import com.lnt.logistics.entity.Hub;
import com.lnt.logistics.service.HubService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hubs")
public class HubController {

    private final HubService hubService;

    public HubController(HubService hubService) {
        this.hubService = hubService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Hub>>> getAllHubs(@RequestParam(value = "search", required = false) String search) {
        List<Hub> list = hubService.searchHubs(search);
        return ResponseEntity.ok(ApiResponse.ok("Hubs retrieved successfully", list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Hub>> getHubById(@PathVariable("id") Long id) {
        Hub hub = hubService.getHubById(id);
        return ResponseEntity.ok(ApiResponse.ok("Hub found", hub));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Hub>> createHub(@Valid @RequestBody Hub hub) {
        Hub created = hubService.createHub(hub);
        return new ResponseEntity<>(ApiResponse.ok("Hub registered successfully", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Hub>> updateHub(@PathVariable("id") Long id, @Valid @RequestBody Hub hub) {
        Hub updated = hubService.updateHub(id, hub);
        return ResponseEntity.ok(ApiResponse.ok("Hub updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHub(@PathVariable("id") Long id) {
        hubService.deleteHub(id);
        return ResponseEntity.ok(ApiResponse.ok("Hub deleted successfully", null));
    }
}
