package com.pge.rider.modules.ride.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRideRequest(
    @NotNull(message = "userId é obrigatório")
    Long userId,
    @NotBlank(message = "origem é obrigatória")
    @Size(max = 255, message = "origem deve ter no máximo 255 caracteres")
    String origem,
    @NotBlank(message = "destino é obrigatório")
    @Size(max = 255, message = "destino deve ter no máximo 255 caracteres")
    String destino
) { }
