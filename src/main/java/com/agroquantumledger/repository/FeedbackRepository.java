package com.agroquantumledger.repository;

import com.agroquantumledger.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByProduct_Id(Long productId);
}
