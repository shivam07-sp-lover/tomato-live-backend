package com.tomato.tomato_live.service;

import com.tomato.tomato_live.entity.*;
import com.tomato.tomato_live.exception.ApiException;
import com.tomato.tomato_live.repository.DispatchOfferRepository;
import com.tomato.tomato_live.repository.OrderRepository;
import com.tomato.tomato_live.repository.RiderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class DispatchService {

    private final RiderRepository riderRepository;
    private final OrderRepository orderRepository;
    private final DispatchOfferRepository offerRepository;
    private final LiveTrackingService liveTrackingService;

    public DispatchService(RiderRepository riderRepository,
                           OrderRepository orderRepository,
                           DispatchOfferRepository offerRepository,
                           LiveTrackingService liveTrackingService) {
        this.riderRepository = riderRepository;
        this.orderRepository = orderRepository;
        this.offerRepository = offerRepository;
        this.liveTrackingService = liveTrackingService;
    }

    @Transactional
    public Rider updateRiderLocation(Long riderId, Double lat, Double lng, boolean online) {
        Rider rider = riderRepository.findById(riderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "RIDER_NOT_FOUND", "Rider not found"));
        rider.setCurrentLat(lat);
        rider.setCurrentLng(lng);
        rider.setOnline(online);
        rider.setLastPingAt(Instant.now());
        return riderRepository.save(rider);
    }

    @Transactional
    public DispatchOffer createOfferForNearestRider(Long orderId) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Order not found"));

        if (order.getRider() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "ALREADY_ASSIGNED", "Order already has a rider");
        }

        List<Rider> available = riderRepository.findAvailableRiders(Instant.now().minusSeconds(60));
        Rider nearest = available.stream()
                .filter(r -> !offerRepository.existsByOrderIdAndRiderId(orderId, r.getId()))
                .min(Comparator.comparingDouble(r -> distance(
                        order.getPickupLat(), order.getPickupLng(),
                        r.getCurrentLat(), r.getCurrentLng())))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_RIDER_AVAILABLE", "No available riders nearby"));

        DispatchOffer offer = new DispatchOffer(order, nearest, Instant.now().plusSeconds(30));
        return offerRepository.save(offer);
    }

    @Transactional
    public DispatchOffer acceptOffer(Long offerId, Long riderId) {
        DispatchOffer offer = offerRepository.findByIdForUpdate(offerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "OFFER_NOT_FOUND", "Offer not found"));

        if (!offer.getRider().getId().equals(riderId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "WRONG_RIDER", "This offer does not belong to you");
        }
        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "OFFER_NOT_PENDING", "Offer is " + offer.getStatus());
        }
        if (offer.getExpiresAt().isBefore(Instant.now())) {
            offer.setStatus(OfferStatus.EXPIRED);
            offerRepository.save(offer);
            throw new ApiException(HttpStatus.CONFLICT, "OFFER_EXPIRED", "Offer expired");
        }

        Rider rider = riderRepository.findByIdForUpdate(riderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "RIDER_NOT_FOUND", "Rider not found"));
        if (rider.getActiveOrders() >= rider.getCapacity()) {
            throw new ApiException(HttpStatus.CONFLICT, "RIDER_FULL", "Rider at max capacity");
        }

        Order order = orderRepository.findByIdForUpdate(offer.getOrder().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Order not found"));

        offer.setStatus(OfferStatus.ACCEPTED);
        rider.setActiveOrders(rider.getActiveOrders() + 1);
        order.setRider(rider);

        offerRepository.save(offer);
        riderRepository.save(rider);
        orderRepository.save(order);

        liveTrackingService.sendUpdate(order.getId(), "rider_assigned", Map.of(
                "orderId", order.getId(),
                "riderId", rider.getId(),
                "lat", rider.getCurrentLat(),
                "lng", rider.getCurrentLng()
        ));

        return offer;
    }

    private double distance(Double lat1, Double lng1, Double lat2, Double lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) return Double.MAX_VALUE;
        double dx = lat1 - lat2;
        double dy = lng1 - lng2;
        return Math.sqrt(dx * dx + dy * dy);
    }
}
