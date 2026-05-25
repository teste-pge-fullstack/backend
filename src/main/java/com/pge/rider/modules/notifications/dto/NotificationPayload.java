package com.pge.rider.modules.notifications.dto;

public record NotificationPayload(
        String eventType,
        Long rideId,
        String origem,
        String destino) {
    public static NotificationPayload newRide(Long rideId, String origem, String destino) {
        return new NotificationPayload("NEW_RIDE", rideId, origem, destino);
    }

    public static NotificationPayload rideTaken(Long rideId) {
        return new NotificationPayload("RIDE_TAKEN", rideId, null, null);
    }

    public static NotificationPayload rideCancelled(Long rideId) {
        return new NotificationPayload("RIDE_CANCELLED", rideId, null, null);
    }

    public static NotificationPayload rideCompleted(Long rideId) {
        return new NotificationPayload("RIDE_COMPLETED", rideId, null, null);
    }
}
