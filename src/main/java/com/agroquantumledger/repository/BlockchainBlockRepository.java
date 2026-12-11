package com.agroquantumledger.repository;

import com.agroquantumledger.entity.BlockchainBlock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlockchainBlockRepository extends JpaRepository<BlockchainBlock, Long> {
    Optional<BlockchainBlock> findTopByOrderByBlockIdDesc();
    List<BlockchainBlock> findByProductCodeOrderByBlockIdAsc(String productCode);
    List<BlockchainBlock> findAllByOrderByBlockIdAsc();
    long countByProductCode(String productCode);
}
