package com.pge.rider.modules.ride.dto;

import jakarta.validation.constraints.NotNull;

public record AcceptRideRequest(
                @NotNull(message = "driverUserId é obrigatório!") Long driverUserId) {
}
