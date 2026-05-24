package com.pge.rider.modules.ride.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pge.rider.modules.ride.domain.Ride;
import com.pge.rider.modules.ride.domain.RideStatus;
import com.pge.rider.modules.ride.dto.CreateRideRequest;
import com.pge.rider.modules.ride.dto.RideResponse;
import com.pge.rider.modules.ride.repository.RideRepository;
import com.pge.rider.modules.user.domain.User;
import com.pge.rider.modules.user.repository.UserRepository;
import com.pge.rider.shared.exception.BusinessException;
import com.pge.rider.shared.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RideService {
    private final RideRepository rideRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<RideResponse> getAllByStatusOrderByCreatedAtAsc() {
        return rideRepository.findAllByStatusOrderByCreatedAtAsc(RideStatus.PENDING)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RideResponse getRideById(Long id) {
        return this.rideRepository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Corrida não encontrada: " + id));
    }

    @Transactional
    public RideResponse createRide(CreateRideRequest request) {
        User user = this.userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado: " + request.userId()));
        if (!user.isClient()) {
            throw new BusinessException("Usuário " + user.getId() + " não é cliente");
        }

        Ride ride = Ride.builder()
                .client(user)
                .origem(request.origem())
                .destino(request.destino())
                .status(RideStatus.PENDING)
                .build();

        return toResponse(this.rideRepository.save(ride));
    }

    private RideResponse toResponse(Ride ride) {
        return RideResponse.builder()
                .id(ride.getId())
                .acceptedAt(ride.getAcceptedAt())
                .clientUserId(ride.getClient().getId())
                .driverName(ride.getDriver() != null ? ride.getDriver().getNome() : null)
                .driverUserId(ride.getDriver() != null ? ride.getDriver().getId() : null)
                .origem(ride.getOrigem())
                .destino(ride.getDestino())
                .status(ride.getStatus())
                .createdAt(ride.getCreatedAt())
                .build();
    }
}
