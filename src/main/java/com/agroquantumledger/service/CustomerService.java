package com.agroquantumledger.service;

import com.agroquantumledger.entity.Feedback;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.User;

import java.util.List;

public interface CustomerService {

    List<Product> searchAvailableProducts(String keyword);

    Feedback submitFeedback(User customer, String productCode, Integer rating, String comment);

    List<Feedback> feedbackForProduct(String productCode);
}
