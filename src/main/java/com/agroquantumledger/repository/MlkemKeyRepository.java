package com.agroquantumledger.repository;

import com.agroquantumledger.entity.MlkemKey;
import com.agroquantumledger.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MlkemKeyRepository extends JpaRepository<MlkemKey, Long> {
    Optional<MlkemKey> findByUser(User user);
}
