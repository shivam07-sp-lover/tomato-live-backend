package com.tomato.tomato_live.controller;

import com.tomato.tomato_live.entity.DispatchOffer;
import com.tomato.tomato_live.entity.OfferStatus;
import com.tomato.tomato_live.entity.Rider;
import com.tomato.tomato_live.repository.DispatchOfferRepository;
import com.tomato.tomato_live.service.DispatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/riders")
public class RiderController {

    private final DispatchService dispatchService;
    private final DispatchOfferRepository offerRepository;

    public RiderController(DispatchService dispatchService, DispatchOfferRepository offerRepository) {
        this.dispatchService = dispatchService;
        this.offerRepository = offerRepository;
    }

    @PostMapping("/{riderId}/location")
    public ResponseEntity<Object> updateLocation(@PathVariable Long riderId, @RequestBody LocationRequest req) {
        Rider r = dispatchService.updateRiderLocation(riderId, req.lat(), req.lng(), req.online() != null ? req.online() : true);
        return ResponseEntity.ok(java.util.Map.of(
                "riderId", r.getId(), "online", r.isOnline(),
                "lat", r.getCurrentLat(), "lng", r.getCurrentLng()
        ));
    }

    @GetMapping("/{riderId}/offers")
    public ResponseEntity<Object> getOffers(@PathVariable Long riderId) {
        java.util.List<java.util.Map<String, Object>> offers = offerRepository.findAll().stream()
                .filter(o -> o.getRider().getId().equals(riderId) && o.getStatus() == OfferStatus.PENDING)
                .map(o -> java.util.Map.<String, Object>of("offer_id", o.getId(), "order_id", o.getOrder().getId()))
                .toList();
        return ResponseEntity.ok(java.util.Map.of("offers", offers));
    }

    @PostMapping("/orders/{orderId}/dispatch")
    public ResponseEntity<Object> dispatchOrder(@PathVariable Long orderId) {
        DispatchOffer offer = dispatchService.createOfferForNearestRider(orderId);
        return ResponseEntity.ok(java.util.Map.of(
                "offerId", offer.getId(), "orderId", offer.getOrder().getId(),
                "riderId", offer.getRider().getId(), "status", offer.getStatus(),
                "expiresAt", offer.getExpiresAt().toString()
        ));
    }

    @PostMapping("/{riderId}/offers/{offerId}/accept")
    public ResponseEntity<Object> acceptOffer(@PathVariable Long riderId, @PathVariable Long offerId) {
        DispatchOffer offer = dispatchService.acceptOffer(offerId, riderId);
        return ResponseEntity.ok(java.util.Map.of(
                "offerId", offer.getId(), "status", offer.getStatus(),
                "orderId", offer.getOrder().getId(), "riderId", offer.getRider().getId()
        ));
    }

    public record LocationRequest(Double lat, Double lng, Boolean online) {}
}