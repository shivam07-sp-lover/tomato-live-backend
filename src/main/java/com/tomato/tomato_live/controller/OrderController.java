package com.tomato.tomato_live.controller;

import com.tomato.tomato_live.entity.Order;
import com.tomato.tomato_live.entity.OrderStatus;
import com.tomato.tomato_live.service.LiveTrackingService;
import com.tomato.tomato_live.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final LiveTrackingService liveTrackingService;

    public OrderController(OrderService orderService, LiveTrackingService liveTrackingService) {
        this.orderService = orderService;
        this.liveTrackingService = liveTrackingService;
    }

    @PostMapping
    public ResponseEntity<Object> createOrder(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody CreateOrderRequest req) {
        Order order = orderService.createOrder(
                idempotencyKey, req.customerId(), req.restaurantId(), req.total(),
                req.pickupLat(), req.pickupLng(), req.dropLat(), req.dropLng()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(orderService.getOrder(id)));
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<Object> updateStatus(@PathVariable Long id, @RequestParam OrderStatus next) {
        Order updated = orderService.transitionStatus(id, next);
        liveTrackingService.sendUpdate(id, "status_update", toResponse(updated));
        return ResponseEntity.ok(toResponse(updated));
    }

    @GetMapping(value = "/{id}/track", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter trackOrder(@PathVariable Long id) {
        return liveTrackingService.subscribe(id);
    }

    private Map<String, Object> toResponse(Order o) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", o.getId());
        map.put("status", o.getStatus());
        map.put("total", o.getTotal());
        map.put("customerId", o.getCustomer().getId());
        map.put("restaurantId", o.getRestaurant().getId());
        map.put("riderId", o.getRider() != null ? o.getRider().getId() : null);
        return map;
    }

    public record CreateOrderRequest(
            Long customerId, Long restaurantId, BigDecimal total,
            Double pickupLat, Double pickupLng, Double dropLat, Double dropLng
    ) {}
}
