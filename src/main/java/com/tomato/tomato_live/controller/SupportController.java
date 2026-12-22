package com.tomato.tomato_live.controller;

import com.tomato.tomato_live.entity.Order;
import com.tomato.tomato_live.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final OrderService orderService;

    public SupportController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/ask")
    public ResponseEntity<Object> askSupport(@RequestBody SupportRequest req) {
        Order order = orderService.getOrder(req.orderId());
        String status = order.getStatus().name();
        String riderInfo = order.getRider() != null
                ? "Rider #" + order.getRider().getId() + " is assigned."
                : "No rider assigned yet.";

        String answer = "Order #" + order.getId() + " is currently " + status + ". " + riderInfo;
        String delayReason = (order.getRider() == null && "READY".equals(status))
                ? "AWAITING_RIDER_ACCEPTANCE" : "NONE";

        return ResponseEntity.ok(Map.of(
                "orderId", order.getId(),
                "status", status,
                "answer", answer,
                "delayReason", delayReason
        ));
    }

    public record SupportRequest(Long orderId, String question) {}
}
