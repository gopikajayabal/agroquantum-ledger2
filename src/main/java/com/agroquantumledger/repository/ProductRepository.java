package com.agroquantumledger.repository;

import com.agroquantumledger.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductCode(String productCode);
    List<Product> findByCurrentStage(Product.ProductStage stage);

    @Query("""
            select p
            from Product p
            join fetch p.harvest h
            join fetch h.crop c
            join fetch c.farm f
            where f.farmer.id = :farmerId
            order by p.id desc
            """)
    List<Product> findAllByFarmerId(@Param("farmerId") Long farmerId);

    List<Product> findByAvailableTrueAndProductCodeContainingIgnoreCase(String keyword);
}
