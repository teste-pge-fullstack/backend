package com.pge.rider.modules.ride.service;

import java.time.Duration;
import java.util.Optional;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import com.pge.rider.modules.ride.dto.RideResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RideStatusCache {

    private static final String KEY_PREFIX = "ride:in_progress:";
    private static final Duration TTL = Duration.ofHours(24);

    private final RedisTemplate<String, Object> redisTemplate;

    public void save(RideResponse ride) {
        String key = KEY_PREFIX + ride.id();
        try {
            redisTemplate.opsForValue().set(key, ride, TTL);
            log.info("Cache atualizado: {}", key);
        } catch (Exception ex) {
            log.error("Falha ao gravar cache {}: {}", key, ex.getMessage());
        }
    }

    public Optional<RideResponse> find(Long rideId) {
        String key = KEY_PREFIX + rideId;
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value instanceof RideResponse cached) {
                return Optional.of(cached);
            }
            return Optional.empty();
        } catch (Exception ex) {
            log.warn("Falha ao ler cache {}: {}", key, ex.getMessage());
            return Optional.empty();
        }
    }

    public void evict(Long rideId) {
        String key = KEY_PREFIX + rideId;
        try {
            redisTemplate.delete(key);
            log.info("Cache removido: {}", key);
        } catch (Exception ex) {
            log.warn("Falha ao remover cache {}: {}", key, ex.getMessage());
        }
    }
}
