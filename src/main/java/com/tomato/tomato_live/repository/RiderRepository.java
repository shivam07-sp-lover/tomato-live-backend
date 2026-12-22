package com.tomato.tomato_live.repository;

import com.tomato.tomato_live.entity.Rider;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RiderRepository extends JpaRepository<Rider, Long> {

    @Query("SELECT r FROM Rider r WHERE r.online = true AND r.activeOrders < r.capacity AND r.lastPingAt > :cutoff AND r.currentLat IS NOT NULL AND r.currentLng IS NOT NULL")
    List<Rider> findAvailableRiders(@Param("cutoff") Instant cutoff);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Rider r WHERE r.id = :id")
    Optional<Rider> findByIdForUpdate(@Param("id") Long id);

    List<Rider> findByOnlineTrueAndLastPingAtBefore(Instant cutoff);
}