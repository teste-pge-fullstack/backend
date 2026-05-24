package com.pge.rider.modules.client.dto;

public record ClientResponse(
        Long userId,
        String nome,
        String email,
        String telefone) {
}