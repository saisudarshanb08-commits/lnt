package com.lnt.logistics.repository;

import com.lnt.logistics.entity.Hub;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HubRepository extends JpaRepository<Hub, Long> {
    Optional<Hub> findByHubCode(String hubCode);
    boolean existsByHubCode(String hubCode);
    List<Hub> findByCityIgnoreCase(String city);
    List<Hub> findByHubNameContainingIgnoreCaseOrHubCodeContainingIgnoreCaseOrCityContainingIgnoreCase(String name, String code, String city);
}
