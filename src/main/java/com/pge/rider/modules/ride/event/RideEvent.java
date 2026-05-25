package com.pge.rider.modules.ride.event;

import java.time.Instant;

public record RideEvent(
        String eventType,
        Long rideId,
        Long clientUserId,
        Long driverUserId,
        String origem,
        String destino,
        Instant occurredAt) {
    public static RideEvent created(Long rideId, Long clientUserId, String origem, String destino) {
        return new RideEvent("RIDE_CREATED", rideId, clientUserId, null, origem, destino, Instant.now());
    }

    public static RideEvent completed(Long rideId, Long driverUserId) {
        return new RideEvent("RIDE_COMPLETED", rideId, null, driverUserId, null, null, Instant.now());
    }

    public static RideEvent accepted(Long rideId, Long driverUserId) {
        return new RideEvent("RIDE_ACCEPTED", rideId, null, driverUserId, null, null, Instant.now());
    }

    public static RideEvent rejected(Long rideId, Long driverUserId) {
        return new RideEvent("RIDE_REJECTED", rideId, null, driverUserId, null, null, Instant.now());
    }

    public static RideEvent timeout(Long rideId) {
        return new RideEvent("RIDE_TIMEOUT", rideId, null, null, null, null, Instant.now());
    }

    public static RideEvent cancelled(Long rideId, Long driverUserId) {
        return new RideEvent("RIDE_CANCELLED", rideId, null, driverUserId, null, null, Instant.now());
    }
}
