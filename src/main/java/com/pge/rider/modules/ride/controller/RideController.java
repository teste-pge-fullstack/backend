package com.pge.rider.modules.ride.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.pge.rider.modules.ride.dto.CreateRideRequest;
import com.pge.rider.modules.ride.dto.RideResponse;
import com.pge.rider.modules.ride.service.RideService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
public class RideController {
    private final RideService service;

    @GetMapping
    public List<RideResponse> listPending() {
        return this.service.getAllByStatusOrderByCreatedAtAsc();
    }

    @GetMapping("/{id}")
    public RideResponse getRideById(@PathVariable Long id) {
        return this.service.getRideById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RideResponse createRide(@Valid @RequestBody CreateRideRequest entity) {
        return this.service.createRide(entity);
    }
}
