package com.tomato.tomato_live.controller;

import com.tomato.tomato_live.entity.WebhookEvent;
import com.tomato.tomato_live.exception.ApiException;
import com.tomato.tomato_live.repository.WebhookEventRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentWebhookController {

    private final WebhookEventRepository webhookEventRepository;

    @Value("${webhook.secret:whsec_aiopen_r2_test}")
    private String webhookSecret;

    public PaymentWebhookController(WebhookEventRepository webhookEventRepository) {
        this.webhookEventRepository = webhookEventRepository;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Object> handleWebhook(
            @RequestHeader(value = "X-Signature", required = false) String signature,
            @RequestBody String rawBody) {
        if (signature == null || !verifySignature(signature, rawBody)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_SIGNATURE", "Webhook signature verification failed");
        }

        String eventId = extractEventId(rawBody);
        if (webhookEventRepository.existsByEventId(eventId)) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_EVENT", "Webhook event already processed");
        }

        webhookEventRepository.save(new WebhookEvent(eventId, "payment_event"));
        return ResponseEntity.ok(Map.of("received", true, "eventId", eventId));
    }

    private boolean verifySignature(String sigHeader, String rawBody) {
        try {
            String timestamp = null;
            String v1 = null;
            for (String part : sigHeader.split(",")) {
                if (part.startsWith("t=")) timestamp = part.substring(2).trim();
                if (part.startsWith("v1=")) v1 = part.substring(3).trim();
            }
            if (timestamp == null || v1 == null) return false;

            String payload = timestamp + "." + rawBody;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expected = HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
            return expected.equalsIgnoreCase(v1);
        } catch (Exception e) {
            return false;
        }
    }

    private String extractEventId(String body) {
        int idx = body.indexOf("\"id\"");
        if (idx == -1) return "evt_" + body.hashCode();
        int colon = body.indexOf(":", idx);
        int q1 = body.indexOf("\"", colon + 1);
        int q2 = body.indexOf("\"", q1 + 1);
        return (q1 != -1 && q2 != -1) ? body.substring(q1 + 1, q2) : "evt_" + body.hashCode();
    }
}
