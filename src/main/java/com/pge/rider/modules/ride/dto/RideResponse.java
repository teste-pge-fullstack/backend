package com.pge.rider.modules.ride.dto;

import java.time.LocalDateTime;

import com.pge.rider.modules.ride.domain.RideStatus;

import lombok.Builder;

@Builder
public record RideResponse(Long id,
        Long clientUserId,
        Long driverUserId,
        String origem,
        String destino,
        RideStatus status,
        String driverName,
        String clientName,
        String clientPhone,
        LocalDateTime createdAt,
        LocalDateTime acceptedAt) {

}
