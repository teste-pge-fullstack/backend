package com.pge.rider.modules.ride.dto;

import jakarta.validation.constraints.NotNull;

public record CompleteRideRequest(
        @NotNull(message = "driverUserId é obrigatório!") Long driverUserId) {

}
