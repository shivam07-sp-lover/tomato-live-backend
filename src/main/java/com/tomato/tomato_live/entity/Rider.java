package com.tomato.tomato_live.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "riders")
public class Rider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    @Column(nullable = false)
    private int capacity = 2;

    @Column(nullable = false)
    private int activeOrders = 0;

    private Double currentLat;
    private Double currentLng;

    @Column(nullable = false)
    private boolean online = false;

    private Instant lastPingAt;

    public Rider() {}
    public Rider(AppUser user, int capacity) {
        this.user = user;
        this.capacity = capacity;
    }

    public boolean isAvailable() {
        return online && activeOrders < capacity && lastPingAt != null
                && lastPingAt.isAfter(Instant.now().minusSeconds(60));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public int getActiveOrders() { return activeOrders; }
    public void setActiveOrders(int activeOrders) { this.activeOrders = activeOrders; }
    public Double getCurrentLat() { return currentLat; }
    public void setCurrentLat(Double currentLat) { this.currentLat = currentLat; }
    public Double getCurrentLng() { return currentLng; }
    public void setCurrentLng(Double currentLng) { this.currentLng = currentLng; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
    public Instant getLastPingAt() { return lastPingAt; }
    public void setLastPingAt(Instant lastPingAt) { this.lastPingAt = lastPingAt; }
}