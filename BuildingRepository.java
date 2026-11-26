package org.example.test.repository;

import org.example.test.entity.Building;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Long> {
    boolean existsByBuildingName(String buildingName);
    boolean existsByBuildingNameAndIdNot(String buildingName, Long id);
    List<Building> findByBuildingNameContainingIgnoreCase(String buildingName);
    List<Building> findByStatus(Short status);
    Page<Building> findAll(Pageable pageable);
}