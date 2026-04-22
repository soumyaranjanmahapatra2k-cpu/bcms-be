package com.bcms.config;

import com.bcms.modules.user.entity.User;
import com.bcms.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Resets seed-user passwords to a known value (Welcome@123) on startup if they
 * still carry the V3 placeholder BCrypt hash. This avoids embedding a brittle
 * pre-computed hash in SQL.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeedPasswordResetRunner implements ApplicationRunner {

    private static final String PLACEHOLDER = "$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC";
    private static final String DEFAULT_PASSWORD = "Welcome@123";

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Override
    public void run(ApplicationArguments args) {
        String hashed = encoder.encode(DEFAULT_PASSWORD);
        int updated = 0;
        for (User u : userRepo.findAll()) {
            if (PLACEHOLDER.equals(u.getPasswordHash())) {
                u.setPasswordHash(hashed);
                userRepo.save(u);
                updated++;
            }
        }
        if (updated > 0) {
            log.info("Seed users: reset password to '{}' for {} accounts", DEFAULT_PASSWORD, updated);
        }
    }
}
