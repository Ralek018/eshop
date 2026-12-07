package com.ralek.e_shop.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "demo.admin.enabled", havingValue = "true")
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final ShopUserRepository shopUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminInitializer(ShopUserRepository shopUserRepository,
                                PasswordEncoder passwordEncoder,
                                @Value("${demo.admin.email}") String email,
                                @Value("${demo.admin.password}") String password) {
        this.shopUserRepository = shopUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim().toLowerCase();
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (shopUserRepository.existsByEmail(email)) {
            return;   
        }
        shopUserRepository.save(new ShopUser(email, passwordEncoder.encode(password), Role.ROLE_ADMIN, true));
        log.info("Created demo admin account {}", email);   
    }
}