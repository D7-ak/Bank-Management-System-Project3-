package com.example.project3.Configuration;

import com.example.project3.Model.User;
import com.example.project3.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin from ADMIN_PASSWORD, because no public endpoint can. Does nothing if it is not set. */
@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

    private static final String USERNAME = "admin";

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.password:}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        if (password.isBlank() || userRepo.findUserByUsername(USERNAME) != null) {
            return;
        }
        userRepo.save(new User(null, USERNAME, passwordEncoder.encode(password), "Administrator",
                "admin@bank.local", "ADMIN", null, null));
    }
}
