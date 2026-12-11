package com.agroquantumledger.repository;

import com.agroquantumledger.entity.Harvest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HarvestRepository extends JpaRepository<Harvest, Long> {
    Optional<Harvest> findByBatchNumber(String batchNumber);

    @Query("""
            select h
            from Harvest h
            join fetch h.crop c
            join fetch c.farm f
            where f.farmer.id = :farmerId
            order by h.id desc
            """)
    List<Harvest> findAllByFarmerId(@Param("farmerId") Long farmerId);
}
