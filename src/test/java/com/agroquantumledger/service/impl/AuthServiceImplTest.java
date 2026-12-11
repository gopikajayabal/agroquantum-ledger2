package com.agroquantumledger.service.impl;

import com.agroquantumledger.dto.RegisterRequest;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.pqc.MlDsaService;
import com.agroquantumledger.pqc.MlKemService;
import com.agroquantumledger.pqc.PqcKeyPair;
import com.agroquantumledger.repository.MldsaKeyRepository;
import com.agroquantumledger.repository.MlkemKeyRepository;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private MlkemKeyRepository mlkemKeyRepository;
    @Mock
    private MldsaKeyRepository mldsaKeyRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private MlKemService mlKemService;
    @Mock
    private MlDsaService mlDsaService;
    @Mock
    private AuditService auditService;

    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AuthServiceImpl(userRepository, mlkemKeyRepository, mldsaKeyRepository, passwordEncoder,
                mlKemService, mlDsaService, auditService);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mlKemService.generateKeyPair()).thenReturn(new PqcKeyPair("kem-public", "kem-private"));
        when(mlDsaService.generateKeyPair()).thenReturn(new PqcKeyPair("dsa-public", "dsa-private"));
    }

    @Test
    void distributorAndRetailerRegistrationsWaitForAdminApproval() {
        assertThat(register(Role.DISTRIBUTOR).isApproved()).isFalse();
        assertThat(register(Role.RETAILER).isApproved()).isFalse();
    }

    @Test
    void farmerRegistrationRemainsApprovedImmediately() {
        assertThat(register(Role.FARMER).isApproved()).isTrue();
    }

    private User register(Role role) {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Test User");
        request.setEmail(role.name().toLowerCase() + "@example.test");
        request.setMobileNumber("1234567890");
        request.setPassword("password123");
        request.setConfirmPassword("password123");
        request.setRole(role.name());
        return service.register(request);
    }
}
