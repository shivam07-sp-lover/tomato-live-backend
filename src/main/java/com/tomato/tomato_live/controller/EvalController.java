package com.tomato.tomato_live.controller;

import com.tomato.tomato_live.entity.AppUser;
import com.tomato.tomato_live.entity.Rider;
import com.tomato.tomato_live.entity.Role;
import com.tomato.tomato_live.repository.AppUserRepository;
import com.tomato.tomato_live.repository.RiderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eval")
public class EvalController {

    private final AppUserRepository userRepository;
    private final RiderRepository riderRepository;

    public EvalController(AppUserRepository userRepository, RiderRepository riderRepository) {
        this.userRepository = userRepository;
        this.riderRepository = riderRepository;
    }

    @PostMapping("/actors")
    public ResponseEntity<Object> createActors(@RequestBody EvalRequest req) {
        double lat = req.near() != null ? req.near().getOrDefault("lat", 28.6139) : 28.6139;
        double lng = req.near() != null ? req.near().getOrDefault("lng", 77.2090) : 77.2090;
        int capacity = req.rider_capacity() > 0 ? req.rider_capacity() : 2;
        String suffix = String.valueOf(System.currentTimeMillis());

        java.util.List<java.util.Map<String, Object>> ridersOut = new java.util.ArrayList<>();
        for (int i = 0; i < req.riders(); i++) {
            AppUser u = userRepository.save(new AppUser("eval_rider_" + suffix + "_" + i, "pass", Role.RIDER));
            Rider r = new Rider(u, capacity);
            r.setOnline(true);
            r.setCurrentLat(lat);
            r.setCurrentLng(lng);
            r.setLastPingAt(Instant.now());
            r = riderRepository.save(r);
            ridersOut.add(java.util.Map.of("id", r.getId(), "token", "token-rider-" + r.getId(), "capacity", r.getCapacity()));
        }

        java.util.List<java.util.Map<String, Object>> restaurantsOut = new java.util.ArrayList<>();
        for (int i = 0; i < req.restaurants(); i++) {
            AppUser u = userRepository.save(new AppUser("eval_rest_" + suffix + "_" + i, "pass", Role.RESTAURANT));
            restaurantsOut.add(java.util.Map.of("id", u.getId(), "token", "token-rest-" + u.getId()));
        }

        java.util.List<java.util.Map<String, Object>> customersOut = new java.util.ArrayList<>();
        for (int i = 0; i < req.customers(); i++) {
            AppUser u = userRepository.save(new AppUser("eval_cust_" + suffix + "_" + i, "pass", Role.CUSTOMER));
            customersOut.add(java.util.Map.of("id", u.getId(), "token", "token-cust-" + u.getId()));
        }

        return ResponseEntity.ok(java.util.Map.of(
                "riders", ridersOut,
                "restaurants", restaurantsOut,
                "customers", customersOut
        ));
    }

    public record EvalRequest(int riders, int restaurants, int customers, java.util.Map<String, Double> near, int rider_capacity) {}
}