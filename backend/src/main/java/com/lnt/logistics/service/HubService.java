package com.lnt.logistics.service;

import com.lnt.logistics.entity.Hub;
import com.lnt.logistics.exception.BusinessValidationException;
import com.lnt.logistics.exception.ResourceNotFoundException;
import com.lnt.logistics.repository.HubRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class HubService {

    private final HubRepository hubRepository;

    public HubService(HubRepository hubRepository) {
        this.hubRepository = hubRepository;
    }

    @Transactional(readOnly = true)
    public List<Hub> getAllHubs() {
        return hubRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Hub getHubById(Long id) {
        return hubRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hub not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Hub getHubByCode(String code) {
        return hubRepository.findByHubCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Hub not found with code: " + code));
    }

    public Hub createHub(Hub hub) {
        if (hubRepository.existsByHubCode(hub.getHubCode())) {
            throw new BusinessValidationException("Hub with code '" + hub.getHubCode() + "' already exists.");
        }
        return hubRepository.save(hub);
    }

    public Hub updateHub(Long id, Hub updated) {
        Hub existing = getHubById(id);
        if (!existing.getHubCode().equalsIgnoreCase(updated.getHubCode()) &&
                hubRepository.existsByHubCode(updated.getHubCode())) {
            throw new BusinessValidationException("Hub code '" + updated.getHubCode() + "' is already in use.");
        }
        existing.setHubCode(updated.getHubCode());
        existing.setHubName(updated.getHubName());
        existing.setCity(updated.getCity());
        existing.setAddress(updated.getAddress());
        existing.setContactNumber(updated.getContactNumber());
        return hubRepository.save(existing);
    }

    public void deleteHub(Long id) {
        Hub hub = getHubById(id);
        try {
            hubRepository.delete(hub);
        } catch (Exception e) {
            throw new BusinessValidationException("Cannot delete Hub ID " + id + " because shipments or tracking events are associated with it.");
        }
    }

    @Transactional(readOnly = true)
    public List<Hub> searchHubs(String query) {
        if (query == null || query.trim().isEmpty()) {
            return hubRepository.findAll();
        }
        return hubRepository.findByHubNameContainingIgnoreCaseOrHubCodeContainingIgnoreCaseOrCityContainingIgnoreCase(query, query, query);
    }
}
