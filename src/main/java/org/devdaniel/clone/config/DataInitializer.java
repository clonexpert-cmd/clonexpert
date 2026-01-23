package org.devdaniel.clone.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.devdaniel.clone.entity.Profile;
import org.devdaniel.clone.entity.ProfileRole;
import org.devdaniel.clone.repository.ProfileRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createAdminIfNotExists();
    }

    private void createAdminIfNotExists() {
        if (profileRepository.findByName("admin").isEmpty()) {
            Profile admin = Profile.builder()
                    .name("admin")
                    .password(passwordEncoder.encode("060IUg<4U,t"))
                    .role(ProfileRole.ADMIN)
                    .credit(3000)
                    .build();

            profileRepository.save(admin);
            log.info("Admin user created successfully with 3000 credits");
        } else {
            log.info("Admin user already exists");
        }
    }
}
