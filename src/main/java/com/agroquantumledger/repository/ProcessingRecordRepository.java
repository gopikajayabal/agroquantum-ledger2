package com.agroquantumledger.repository;

import com.agroquantumledger.entity.ProcessingRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProcessingRecordRepository extends JpaRepository<ProcessingRecord, Long> {
    List<ProcessingRecord> findByProcessor_Id(Long processorId);
    List<ProcessingRecord> findByProduct_Id(Long productId);
}
