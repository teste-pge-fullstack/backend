package com.pge.rider.modules.driver.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pge.rider.modules.driver.domain.DriverProfile;


public interface DriverProfileRepository extends JpaRepository<DriverProfile, Long> {
    
}
