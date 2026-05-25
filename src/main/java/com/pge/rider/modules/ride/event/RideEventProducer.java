package com.pge.rider.modules.ride.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RideEventProducer {
    @Value("${app.kafka.topics.ride-events}")
    private String topic;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publish(RideEvent event) {
        log.info("Publicando evento {} ride={}", event.eventType(), event.rideId());
        kafkaTemplate.send(topic, String.valueOf(event.rideId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Falha ao publicar evento {} ride={}", event.eventType(), event.rideId(), ex);
                    }
                });
    }
}
