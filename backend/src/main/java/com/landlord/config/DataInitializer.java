package com.landlord.config;

import com.landlord.entity.SystemSettings;
import com.landlord.entity.User;
import com.landlord.repository.SystemSettingsRepository;
import com.landlord.repository.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public ApplicationRunner init(UserRepository userRepo, SystemSettingsRepository settingsRepo, PasswordEncoder encoder) {
        return args -> {
            if (!userRepo.existsByUsername("admin")) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole("ADMIN");
                userRepo.save(admin);
            }
            if (!settingsRepo.existsById(1L)) {
                settingsRepo.save(new SystemSettings());
            }
        };
    }
}
