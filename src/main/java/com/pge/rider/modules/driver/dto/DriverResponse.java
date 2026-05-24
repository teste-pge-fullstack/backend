package com.pge.rider.modules.driver.dto;

import lombok.Builder;

@Builder
public record DriverResponse(
        Long userId,
        String nome,
        String email,
        String telefone,
        String cnh,
        Boolean ativo) {
}
