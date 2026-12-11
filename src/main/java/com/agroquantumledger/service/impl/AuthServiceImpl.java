package com.agroquantumledger.service.impl;

import com.agroquantumledger.dto.ChangePasswordRequest;
import com.agroquantumledger.dto.RegisterRequest;
import com.agroquantumledger.entity.*;
import com.agroquantumledger.exception.DuplicateResourceException;
import com.agroquantumledger.exception.ResourceNotFoundException;
import com.agroquantumledger.pqc.MlDsaService;
import com.agroquantumledger.pqc.MlKemService;
import com.agroquantumledger.pqc.PqcKeyPair;
import com.agroquantumledger.repository.MldsaKeyRepository;
import com.agroquantumledger.repository.MlkemKeyRepository;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.AuditService;
import com.agroquantumledger.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles the full registration pipeline described in the spec:
 * validate -> encrypt password (BCrypt) -> generate UUID -> generate ML-KEM key pair ->
 * generate ML-DSA key pair -> store user + public keys -> assign role -> save.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final MlkemKeyRepository mlkemKeyRepository;
    private final MldsaKeyRepository mldsaKeyRepository;
    private final PasswordEncoder passwordEncoder;
    private final MlKemService mlKemService;
    private final MlDsaService mlDsaService;
    private final AuditService auditService;

    private final Map<String, String> resetTokens = new ConcurrentHashMap<>();

    public AuthServiceImpl(UserRepository userRepository, MlkemKeyRepository mlkemKeyRepository,
                            MldsaKeyRepository mldsaKeyRepository, PasswordEncoder passwordEncoder,
                            MlKemService mlKemService, MlDsaService mlDsaService, AuditService auditService) {
        this.userRepository = userRepository;
        this.mlkemKeyRepository = mlkemKeyRepository;
        this.mldsaKeyRepository = mldsaKeyRepository;
        this.passwordEncoder = passwordEncoder;
        this.mlKemService = mlKemService;
        this.mlDsaService = mlDsaService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public User register(RegisterRequest request) {
        if (!request.passwordsMatch()) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An account already exists for " + request.getEmail());
        }

        Role role;
        try {
            role = request.roleEnum();
        } catch (Exception e) {
            throw new IllegalArgumentException("A valid role is required");
        }
        if (role == Role.ADMIN && !userRepository.findByRole(Role.ADMIN).isEmpty()) {
            throw new IllegalArgumentException("Admin accounts cannot be registered this way");
        }

        User user = User.builder()
                .uuid(UUID.randomUUID().toString())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .mobileNumber(request.getMobileNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .organization(request.getOrganization())
                .address(request.getAddress())
                .state(request.getState())
                .district(request.getDistrict())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .governmentId(request.getGovernmentId())
                .profilePhotoPath(storeProfilePhoto(request.getProfilePhoto()))
                .enabled(true)
                .approved(role != Role.DISTRIBUTOR && role != Role.RETAILER)
                .build();

        User savedUser = userRepository.save(user);

        PqcKeyPair kemPair = mlKemService.generateKeyPair();
        mlkemKeyRepository.save(MlkemKey.builder()
                .user(savedUser)
                .publicKeyBase64(kemPair.publicKeyBase64())
                .privateKeyBase64(kemPair.privateKeyBase64())
                .algorithm("ML-KEM-768")
                .build());

        PqcKeyPair dsaPair = mlDsaService.generateKeyPair();
        mldsaKeyRepository.save(MldsaKey.builder()
                .user(savedUser)
                .publicKeyBase64(dsaPair.publicKeyBase64())
                .privateKeyBase64(dsaPair.privateKeyBase64())
                .algorithm("ML-DSA-65")
                .build());

        auditService.log(savedUser.getEmail(), "USER_REGISTERED", "User", savedUser.getUuid(),
                "Registered as " + savedUser.getRole() + " with ML-KEM/ML-DSA key pairs generated");

        log.info("Registered new user {} with role {} and PQC key pairs", savedUser.getEmail(), savedUser.getRole());
        return savedUser;
    }

    @Override
    @Transactional
    public void changePassword(String userEmail, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        auditService.log(userEmail, "PASSWORD_CHANGED", "User", user.getUuid(), "Password changed by user");
    }

    @Override
    public void initiatePasswordReset(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            resetTokens.put(token, email);
            log.info("Password reset requested for {}. Reset link token: {}", email, token);
        });
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        String email = resetTokens.remove(token);
        if (email == null) {
            throw new IllegalArgumentException("Invalid or expired password reset link");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        auditService.log(email, "PASSWORD_RESET", "User", user.getUuid(), "Password reset via forgot-password flow");
    }

    private String storeProfilePhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            Path dir = Path.of("uploads/profiles/");
            Files.createDirectories(dir);
            String safeName = UUID.randomUUID() + "_" + StringUtils.cleanPath(file.getOriginalFilename());
            Path target = dir.resolve(safeName);
            file.transferTo(target);
            return target.toString();
        } catch (IOException e) {
            log.error("Failed to store profile photo", e);
            return null;
        }
    }
}
