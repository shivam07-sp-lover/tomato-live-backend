package com.tomato.tomato_live;

import com.tomato.tomato_live.entity.AppUser;
import com.tomato.tomato_live.entity.Rider;
import com.tomato.tomato_live.entity.Role;
import com.tomato.tomato_live.repository.AppUserRepository;
import com.tomato.tomato_live.repository.RiderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final RiderRepository riderRepository;

    public DataSeeder(AppUserRepository userRepository, RiderRepository riderRepository) {
        this.userRepository = userRepository;
        this.riderRepository = riderRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            AppUser customer = userRepository.save(new AppUser("customer1", "pass123", Role.CUSTOMER));
            AppUser restaurant = userRepository.save(new AppUser("restaurant1", "pass123", Role.RESTAURANT));
            AppUser riderUser = userRepository.save(new AppUser("rider1", "pass123", Role.RIDER));

            Rider rider = new Rider(riderUser, 2);
            rider.setOnline(true);
            rider.setCurrentLat(28.6139);
            rider.setCurrentLng(77.2090);
            rider.setLastPingAt(Instant.now());
            riderRepository.save(rider);

            System.out.println("SEEDED -> customerId=" + customer.getId()
                    + ", restaurantId=" + restaurant.getId()
                    + ", riderId=" + rider.getId());
        }
    }
}
