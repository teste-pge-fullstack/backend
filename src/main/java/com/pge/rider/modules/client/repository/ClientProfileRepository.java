package com.pge.rider.modules.client.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pge.rider.modules.client.domain.ClientProfile;

public interface ClientProfileRepository extends JpaRepository<ClientProfile, Long> {

}
