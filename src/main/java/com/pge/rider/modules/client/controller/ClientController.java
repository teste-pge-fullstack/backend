package com.pge.rider.modules.client.controller;

import org.springframework.web.bind.annotation.RestController;

import com.pge.rider.modules.client.dto.ClientResponse;
import com.pge.rider.modules.client.service.ClientService;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService service;

    @GetMapping
    public List<ClientResponse> findAll() {
        return this.service.getAllClients();
    }

    @GetMapping("/{id}")
    public ClientResponse getMe(@PathVariable Long id) {
        return this.service.getMe(id);
    }

}
