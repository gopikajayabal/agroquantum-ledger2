package com.agroquantumledger.repository;

import com.agroquantumledger.entity.RetailSaleRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RetailSaleRequestRepository extends JpaRepository<RetailSaleRequest, Long> {
    List<RetailSaleRequest> findByCustomer_IdAndStatusOrderByRequestedAtDesc(
            Long customerId, RetailSaleRequest.Status status);
    List<RetailSaleRequest> findByRetailer_IdOrderByRequestedAtDesc(Long retailerId);
    long countByCustomer_IdAndStatus(Long customerId, RetailSaleRequest.Status status);

    @Query("select coalesce(sum(r.quantity), 0) from RetailSaleRequest r "
            + "where r.inventory.id = :inventoryId and r.status = :status")
    long sumQuantityByInventoryAndStatus(@Param("inventoryId") Long inventoryId,
                                         @Param("status") RetailSaleRequest.Status status);
}
