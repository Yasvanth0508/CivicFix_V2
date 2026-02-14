package com.civicfix.repository;

import com.civicfix.entity.LocationZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationZoneRepository extends JpaRepository<LocationZone, Long> {
    Optional<LocationZone> findByName(String name);
}
