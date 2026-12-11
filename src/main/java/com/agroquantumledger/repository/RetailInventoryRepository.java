package com.agroquantumledger.repository;

import com.agroquantumledger.entity.RetailInventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RetailInventoryRepository extends JpaRepository<RetailInventory, Long> {
    List<RetailInventory> findByRetailer_Id(Long retailerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from RetailInventory i where i.id = :inventoryId")
    Optional<RetailInventory> findByIdForUpdate(@Param("inventoryId") Long inventoryId);
}
