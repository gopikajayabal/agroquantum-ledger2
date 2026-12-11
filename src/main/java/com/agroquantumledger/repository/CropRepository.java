package com.agroquantumledger.repository;

import com.agroquantumledger.entity.Crop;
import com.agroquantumledger.entity.Farm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CropRepository extends JpaRepository<Crop, Long> {
    List<Crop> findByFarm(Farm farm);

    @Query("""
            select c
            from Crop c
            join fetch c.farm f
            where f.farmer.id = :farmerId
            order by c.id desc
            """)
    List<Crop> findAllByFarmerId(@Param("farmerId") Long farmerId);
}
