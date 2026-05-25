package com.pge.rider.modules.ride.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.pge.rider.modules.ride.domain.Ride;
import com.pge.rider.modules.ride.domain.RideStatus;
import com.pge.rider.modules.ride.event.RideEvent;
import com.pge.rider.modules.ride.event.RideEventProducer;
import com.pge.rider.modules.ride.repository.RideRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RideTimeoutScheduler {

    private final RideRepository rideRepository;
    private final RideEventProducer eventProducer;

    @Value("${app.ride.timeout-seconds:60}")
    private long timeoutSeconds;

    @Scheduled(fixedDelayString = "${app.ride.scheduler-interval-ms:30000}")
    @Transactional
    public void cancelExpiredRides() {
        LocalDateTime cutoff = LocalDateTime.now().minusSeconds(timeoutSeconds);
        List<Ride> expired = rideRepository.findAllByStatusAndCreatedAtBefore(
                RideStatus.PENDING, cutoff);

        if (expired.isEmpty()) {
            return;
        }

        log.info("Encontradas {} corridas expiradas (>{}s) para cancelamento",
                expired.size(), timeoutSeconds);

        for (Ride ride : expired) {
            ride.cancel(null);
            rideRepository.save(ride);
            eventProducer.publish(RideEvent.timeout(ride.getId()));
            log.info("Corrida {} cancelada por timeout", ride.getId());
        }
    }
}
