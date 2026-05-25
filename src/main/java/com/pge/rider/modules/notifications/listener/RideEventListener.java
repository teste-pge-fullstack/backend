package com.pge.rider.modules.notifications.listener;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.pge.rider.modules.notifications.dto.NotificationPayload;
import com.pge.rider.modules.notifications.service.NotificationService;
import com.pge.rider.modules.ride.event.RideEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RideEventListener {

    private final NotificationService notificationService;

    @KafkaListener(topics = "${app.kafka.topics.ride-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void onRideEvent(RideEvent event) {
        log.info("Recebido {} ride={}", event.eventType(), event.rideId());

        switch (event.eventType()) {
            case "RIDE_CREATED" -> notificationService.broadcast(
                    "NEW_RIDE",
                    NotificationPayload.newRide(event.rideId(), event.origem(), event.destino()));
            case "RIDE_ACCEPTED" -> notificationService.broadcast(
                    "RIDE_TAKEN",
                    NotificationPayload.rideTaken(event.rideId()));
            case "RIDE_COMPLETED" -> notificationService.broadcast(
                    "RIDE_COMPLETED",
                    NotificationPayload.rideCompleted(event.rideId()));
            case "RIDE_CANCELLED", "RIDE_TIMEOUT" -> notificationService.broadcast(
                    "RIDE_CANCELLED",
                    NotificationPayload.rideCancelled(event.rideId()));
            default -> log.debug("Evento {} ignorado", event.eventType());
        }
    }
}
