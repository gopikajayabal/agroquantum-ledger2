package com.agroquantumledger.service;

import com.agroquantumledger.entity.RetailInventory;
import com.agroquantumledger.entity.Transportation;
import com.agroquantumledger.entity.User;

import java.util.List;

public interface RetailerService {

    /** Deliveries assigned to this retailer and marked delivered. */
    List<Transportation> availableForRetail(User retailer);

    List<RetailInventory> myInventory(User retailer);

    RetailInventory receiveIntoInventory(User retailer, String productCode, Double sellingPrice,
                                          Integer stockQuantity, String shelfLocation);

}
