package com.agroquantumledger.service;

import com.agroquantumledger.entity.RetailSaleRequest;
import com.agroquantumledger.entity.User;
import org.springframework.lang.NonNull;

import java.util.List;

public interface RetailSaleService {
    RetailSaleRequest requestSale(User retailer, @NonNull Long inventoryId, Integer quantity, String customerEmail);
    List<RetailSaleRequest> pendingForCustomer(User customer);
    List<RetailSaleRequest> forRetailer(User retailer);
    long pendingCount(User customer);
    void confirmSale(User customer, @NonNull Long requestId);
    void declineSale(User customer, @NonNull Long requestId);
}
