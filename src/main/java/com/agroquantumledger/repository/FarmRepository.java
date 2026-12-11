package com.agroquantumledger.repository;

import com.agroquantumledger.entity.Farm;
import com.agroquantumledger.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FarmRepository extends JpaRepository<Farm, Long> {
    List<Farm> findByFarmer(User farmer);

    @Query("select f from Farm f where f.farmer.id = :farmerId order by f.id")
    List<Farm> findAllByFarmerId(@Param("farmerId") Long farmerId);
}
