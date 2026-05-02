package com.example.rediscache.bootstrap;

import com.example.rediscache.model.UserPlan;
import com.example.rediscache.model.UserProfile;
import com.example.rediscache.repository.UserProfileRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoDataLoader implements CommandLineRunner {

    private final UserProfileRepository userProfileRepository;

    public DemoDataLoader(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    @Override
    public void run(String... args) {
        if (userProfileRepository.count() > 0) {
            return;
        }

        userProfileRepository.save(new UserProfile("Asha", "asha@example.com", UserPlan.PREMIUM));
        userProfileRepository.save(new UserProfile("Ravi", "ravi@example.com", UserPlan.FREE));
        userProfileRepository.save(new UserProfile("Maya", "maya@example.com", UserPlan.ENTERPRISE));
    }
}
