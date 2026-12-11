package com.agroquantumledger.repository;

import com.agroquantumledger.entity.MldsaKey;
import com.agroquantumledger.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MldsaKeyRepository extends JpaRepository<MldsaKey, Long> {
    Optional<MldsaKey> findByUser(User user);
}
