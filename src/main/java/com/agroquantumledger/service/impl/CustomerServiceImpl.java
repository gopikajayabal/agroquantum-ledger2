package com.agroquantumledger.service.impl;

import com.agroquantumledger.entity.Feedback;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.exception.ResourceNotFoundException;
import com.agroquantumledger.repository.FeedbackRepository;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final ProductRepository productRepository;
    private final FeedbackRepository feedbackRepository;

    public CustomerServiceImpl(ProductRepository productRepository, FeedbackRepository feedbackRepository) {
        this.productRepository = productRepository;
        this.feedbackRepository = feedbackRepository;
    }

    @Override
    public List<Product> searchAvailableProducts(String keyword) {
        String q = keyword == null ? "" : keyword;
        return productRepository.findByAvailableTrueAndProductCodeContainingIgnoreCase(q);
    }

    @Override
    @Transactional
    public Feedback submitFeedback(User customer, String productCode, Integer rating, String comment) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productCode));

        Feedback feedback = Feedback.builder()
                .customer(customer)
                .product(product)
                .rating(rating)
                .comment(comment)
                .build();
        return feedbackRepository.save(feedback);
    }

    @Override
    public List<Feedback> feedbackForProduct(String productCode) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productCode));
        return feedbackRepository.findByProduct_Id(product.getId());
    }
}
