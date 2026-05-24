package com.pge.rider.modules.client.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.pge.rider.modules.client.dto.ClientResponse;
import com.pge.rider.modules.client.repository.ClientProfileRepository;
import com.pge.rider.shared.exception.ResourceNotFoundException;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientProfileRepository repository;

    @Transactional(readOnly = true)
    public List<ClientResponse> getAllClients() {
        return this.repository.findAll().stream()
                .map(client -> new ClientResponse(
                        client.getUserId(),
                        client.getUser().getNome(),
                        client.getUser().getEmail(),
                        client.getUser().getTelefone()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse getMe(Long id) {
        return this.repository.findById(id)
                .map(client -> new ClientResponse(
                        client.getUserId(),
                        client.getUser().getNome(),
                        client.getUser().getEmail(),
                        client.getUser().getTelefone()))
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado: " + id));
    }

}
