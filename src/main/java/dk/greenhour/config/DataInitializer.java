package dk.greenhour.config;

import dk.greenhour.domain.user.EnergyZone;
import dk.greenhour.domain.user.PreferenceMode;
import dk.greenhour.domain.user.User;
import dk.greenhour.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Creates a default test user (ID=1) on startup if none exists.
 * This supports the hardcoded CURRENT_USER_ID=1 used by the Web UI
 * in Milestone 3, before authentication is implemented.
 *
 * Safe to leave in production: only runs if the user table is empty.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() == 0) {
            User defaultUser = User.builder()
                    .email("demo@greenhour.dk")
                    .passwordHash("demo")          // hashed properly in auth milestone
                    .firstName("Demo")
                    .lastName("User")
                    .energyZone(EnergyZone.DK1)
                    .preferenceMode(PreferenceMode.COST_SAVING)
                    .electricityProvider("Ørsted")
                    .build();

            userRepository.save(defaultUser);
            log.info("Created default demo user: demo@greenhour.dk (ID will be 1)");
        } else {
            log.debug("Users already exist – skipping data initializer.");
        }
    }
}
