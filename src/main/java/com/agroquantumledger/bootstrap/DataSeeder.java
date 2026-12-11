package com.agroquantumledger.bootstrap;

import com.agroquantumledger.dto.RegisterRequest;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds exactly one ADMIN account on first startup. ADMIN has no registration page at all —
 * this is the only way one gets created, so the app is never left with zero admins and never
 * lets someone self-register their way into that role.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final AuthService authService;

    @Value("${app.admin.default-email:admin@gmail.com}")
    private String defaultAdminEmail;

    @Value("${app.admin.default-password:admin123}")
    private String defaultAdminPassword;

    public DataSeeder(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!userRepository.findByRole(Role.ADMIN).isEmpty()) {
            return;
        }

        RegisterRequest request = new RegisterRequest();
        request.setFullName("System Administrator");
        request.setEmail(defaultAdminEmail);
        request.setMobileNumber("0000000000");
        request.setPassword(defaultAdminPassword);
        request.setConfirmPassword(defaultAdminPassword);
        request.setRole(Role.ADMIN.name());
        request.setCountry("N/A");

        try {
            authService.register(request);
            log.warn("Seeded default admin account [{}] — log in and change the password immediately.", defaultAdminEmail);
        } catch (Exception e) {
            log.error("Could not seed default admin account [{}]: {}", defaultAdminEmail, e.getMessage());
        }
    }
}
