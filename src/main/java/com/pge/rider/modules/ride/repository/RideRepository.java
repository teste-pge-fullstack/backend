package com.pge.rider.modules.ride.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pge.rider.modules.ride.domain.Ride;
import com.pge.rider.modules.ride.domain.RideStatus;

public interface RideRepository extends JpaRepository<Ride, Long> {
    List<Ride> findAllByStatusOrderByCreatedAtAsc(RideStatus status);

    List<Ride> findAllByStatusAndCreatedAtBefore(RideStatus status, LocalDateTime cutoff);
}
