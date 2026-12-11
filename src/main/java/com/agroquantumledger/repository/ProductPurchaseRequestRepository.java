package com.agroquantumledger.repository;

import com.agroquantumledger.entity.ProductPurchaseRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductPurchaseRequestRepository extends JpaRepository<ProductPurchaseRequest, Long> {
    boolean existsByProduct_IdAndStatus(Long productId, ProductPurchaseRequest.Status status);
    boolean existsByProduct_IdAndDistributor_IdAndStatus(
            Long productId, Long distributorId, ProductPurchaseRequest.Status status);
    @Query("""
            select r
            from ProductPurchaseRequest r
            join fetch r.product p
            join fetch p.harvest h
            join fetch h.crop c
            join fetch r.distributor d
            where r.farmer.id = :farmerId and r.status = :status
            order by r.requestedAt desc
            """)
    List<ProductPurchaseRequest> findByFarmerAndStatus(
            @Param("farmerId") Long farmerId,
            @Param("status") ProductPurchaseRequest.Status status);

    @Query("""
            select r
            from ProductPurchaseRequest r
            join fetch r.product
            join fetch r.farmer
            where r.distributor.id = :distributorId
            order by r.requestedAt desc
            """)
    List<ProductPurchaseRequest> findByDistributor(@Param("distributorId") Long distributorId);
    List<ProductPurchaseRequest> findByProduct_IdAndStatus(Long productId, ProductPurchaseRequest.Status status);
}
