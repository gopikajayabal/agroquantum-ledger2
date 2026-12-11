package com.agroquantumledger.repository;

import com.agroquantumledger.entity.Role;
import com.agroquantumledger.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:user-repository;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findsOnlyPendingDistributorAndRetailerRegistrations() {
        User pendingDistributor = saveUser("pending-distributor", Role.DISTRIBUTOR, false);
        User pendingRetailer = saveUser("pending-retailer", Role.RETAILER, false);
        saveUser("pending-farmer", Role.FARMER, false);
        saveUser("approved-retailer", Role.RETAILER, true);

        assertThat(userRepository.findByRoleInAndApprovedFalse(List.of(Role.DISTRIBUTOR, Role.RETAILER)))
                .extracting(User::getId)
                .containsExactlyInAnyOrder(pendingDistributor.getId(), pendingRetailer.getId());
    }

    private User saveUser(String emailPrefix, Role role, boolean approved) {
        return userRepository.saveAndFlush(User.builder()
                .fullName("Test User")
                .email(emailPrefix + "@example.test")
                .mobileNumber("0000000000")
                .password("test")
                .role(role)
                .approved(approved)
                .build());
    }
}
