package com.tomato.tomato_live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "webhook_events")
public class WebhookEvent {
    @Id
    @Column(nullable = false, unique = true)
    private String eventId;

    private String eventType;
    private Instant processedAt = Instant.now();

    public WebhookEvent() {}
    public WebhookEvent(String eventId, String eventType) {
        this.eventId = eventId;
        this.eventType = eventType;
    }

    public String getEventId() { return eventId; }
    public String getEventType() { return eventType; }
    public Instant getProcessedAt() { return processedAt; }
}