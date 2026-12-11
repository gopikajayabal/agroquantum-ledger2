package com.agroquantumledger.repository;

import com.agroquantumledger.entity.Transportation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransportationRepository extends JpaRepository<Transportation, Long> {
    List<Transportation> findByDistributor_Id(Long distributorId);
    List<Transportation> findByProduct_Id(Long productId);
    List<Transportation> findByRetailer_IdAndDeliveryStatus(Long retailerId, String deliveryStatus);
    Optional<Transportation> findByProduct_IdAndRetailer_IdAndDeliveryStatus(
            Long productId, Long retailerId, String deliveryStatus);
}
