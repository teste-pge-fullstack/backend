package com.pge.rider.modules.driver.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pge.rider.modules.driver.domain.DriverProfile;
import com.pge.rider.modules.driver.dto.DriverResponse;
import com.pge.rider.modules.driver.repository.DriverProfileRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DriverService {
    private final DriverProfileRepository driverRepository;

    @Transactional(readOnly = true)
    public List<DriverResponse> getAllDrivers() {
        return this.driverRepository
                .findAll().stream().map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DriverResponse getById(Long id) {
        return toResponse(
                this.driverRepository.findById(id).orElseThrow(() -> new RuntimeException("Erro ao buscar motorista")));
    }

    private DriverResponse toResponse(DriverProfile profile) {
        return new DriverResponse(
                profile.getUserId(),
                profile.getUser().getNome(),
                profile.getUser().getEmail(),
                profile.getUser().getTelefone(),
                profile.getCnh(),
                profile.isAtivo());
    }
}
