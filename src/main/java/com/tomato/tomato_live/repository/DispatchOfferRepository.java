package com.tomato.tomato_live.repository;

import com.tomato.tomato_live.entity.DispatchOffer;
import com.tomato.tomato_live.entity.OfferStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DispatchOfferRepository extends JpaRepository<DispatchOffer, Long> {
    List<DispatchOffer> findByRiderIdAndStatus(Long riderId, OfferStatus status);

    List<DispatchOffer> findByStatusAndExpiresAtBefore(OfferStatus status, Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM DispatchOffer o WHERE o.id = :id")
    Optional<DispatchOffer> findByIdForUpdate(@Param("id") Long id);

    boolean existsByOrderIdAndRiderId(Long orderId, Long riderId);
}