package com.pge.rider.modules.ride.domain;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.pge.rider.modules.user.domain.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rides")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Ride {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_user_id", nullable = false)
    private User client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_user_id")
    private User driver;

    @Column(name = "origem", nullable = false, length = 255)
    private String origem;

    @Column(name = "destino", nullable = false, length = 255)
    private String destino;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RideStatus status;

    @Version
    @Column(nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public boolean canBeAccepted() {
        return status == RideStatus.PENDING;
    }

    public boolean canBeCompleted() {
        return status == RideStatus.IN_PROGRESS;
    }

    public boolean canBeCancelled() {
        return status == RideStatus.PENDING || status == RideStatus.IN_PROGRESS;
    }

    public void cancel(Long driverUserId) {
        this.status = RideStatus.CANCELLED;
    }

    public void complete(Long driverUserId) {
        this.status = RideStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void accept(User driver) {
        this.driver = driver;
        this.status = RideStatus.IN_PROGRESS;
        this.acceptedAt = LocalDateTime.now();
    }
}
