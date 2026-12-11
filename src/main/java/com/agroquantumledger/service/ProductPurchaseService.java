package com.agroquantumledger.service;

import com.agroquantumledger.entity.ProductPurchaseRequest;
import com.agroquantumledger.entity.User;

import java.util.List;

public interface ProductPurchaseService {
    ProductPurchaseRequest requestPurchase(User distributor, String productCode);
    List<ProductPurchaseRequest> pendingForFarmer(User farmer);
    List<ProductPurchaseRequest> requestsByDistributor(User distributor);
    ProductPurchaseRequest resolveRequest(User farmer, Long requestId, boolean approved);
}
