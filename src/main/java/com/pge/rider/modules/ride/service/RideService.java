package com.pge.rider.modules.ride.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pge.rider.modules.ride.domain.Ride;
import com.pge.rider.modules.ride.domain.RideStatus;
import com.pge.rider.modules.ride.dto.CreateRideRequest;
import com.pge.rider.modules.ride.dto.RideResponse;
import com.pge.rider.modules.ride.event.RideEvent;
import com.pge.rider.modules.ride.event.RideEventProducer;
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
    private final RideEventProducer eventProducer;
    private final RideStatusCache statusCache;

    @Transactional(readOnly = true)
    public List<RideResponse> getAllByStatusOrderByCreatedAtAsc() {
        return rideRepository.findAllByStatusOrderByCreatedAtAsc(RideStatus.PENDING)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RideResponse getRideById(Long id) {
        return statusCache.find(id)
                .orElseGet(() -> rideRepository.findById(id)
                        .map(this::toResponse)
                        .orElseThrow(() -> new ResourceNotFoundException("Corrida não encontrada: " + id)));
    }

    @Transactional
    public RideResponse createRide(CreateRideRequest request) {
        User user = userRepository.findById(request.userId())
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

        Ride saved = rideRepository.save(ride);
        eventProducer.publish(
                RideEvent.created(saved.getId(), saved.getClient().getId(),
                        saved.getOrigem(), saved.getDestino()));
        return toResponse(saved);
    }

    @Transactional
    public RideResponse acceptRide(Long rideId, Long driverUserId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Corrida não encontrada: " + rideId));

        if (!ride.canBeAccepted()) {
            throw new BusinessException("Corrida " + rideId + " não pode ser aceita");
        }

        User driver = userRepository.findById(driverUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Motorista não encontrado: " + driverUserId));

        if (!driver.isDriver()) {
            throw new BusinessException("Usuário " + driverUserId + " não é motorista ativo");
        }

        ride.accept(driver);
        Ride saved = rideRepository.save(ride);

        RideResponse response = toResponse(saved);
        statusCache.save(response);
        eventProducer.publish(RideEvent.accepted(rideId, driverUserId));
        return response;
    }

    @Transactional
    public RideResponse completeRide(Long rideId, Long driverUserId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Corrida não encontrada: " + rideId));

        if (!ride.canBeCompleted()) {
            throw new BusinessException("Corrida " + rideId + " não pode ser completada");
        }

        verifyOwnership(ride, driverUserId);
        ride.complete(driverUserId);

        Ride saved = rideRepository.save(ride);
        statusCache.evict(rideId);
        eventProducer.publish(RideEvent.completed(rideId, driverUserId));
        return toResponse(saved);
    }

    @Transactional
    public RideResponse cancelRide(Long rideId, Long driverUserId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Corrida não encontrada: " + rideId));

        if (!ride.canBeCancelled()) {
            throw new BusinessException("Corrida " + rideId + " não pode ser cancelada");
        }

        if (ride.getDriver() != null) {
            verifyOwnership(ride, driverUserId);
        }
        ride.cancel(driverUserId);

        Ride saved = rideRepository.save(ride);
        statusCache.evict(rideId);
        eventProducer.publish(RideEvent.cancelled(rideId, driverUserId));
        return toResponse(saved);
    }

    private void verifyOwnership(Ride ride, Long driverUserId) {
        if (ride.getDriver() == null || !ride.getDriver().getId().equals(driverUserId)) {
            throw new BusinessException(
                    "Motorista " + driverUserId + " não pode operar a corrida " + ride.getId());
        }
    }

    private RideResponse toResponse(Ride ride) {
        return RideResponse.builder()
                .id(ride.getId())
                .acceptedAt(ride.getAcceptedAt())
                .clientPhone(ride.getClient().getTelefone())
                .clientUserId(ride.getClient().getId())
                .driverName(ride.getDriver() != null ? ride.getDriver().getNome() : null)
                .driverUserId(ride.getDriver() != null ? ride.getDriver().getId() : null)
                .clientName(ride.getClient().getNome())
                .origem(ride.getOrigem())
                .destino(ride.getDestino())
                .status(ride.getStatus())
                .createdAt(ride.getCreatedAt())
                .build();
    }
}
