package com.agroquantumledger.service;

import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.ProcessingRecord;
import com.agroquantumledger.entity.Transportation;
import com.agroquantumledger.entity.User;

import java.time.LocalDate;
import java.util.List;

public interface DistributorService {

    /** Products harvested and awaiting processing (the old Processor module, now part of Distributor). */
    List<Product> incomingProducts();

    List<ProcessingRecord> myProcessingRecords(User distributor);

    /** Verifies the farmer's blockchain transaction, then records processing details and appends a new signed block. */
    ProcessingRecord processProduct(User distributor, String productCode, boolean cleaningDone, boolean sortingDone,
                                     String packagingType, String qualityTestResult, LocalDate expiryDate,
                                     String storageInformation);

    /** Products that have finished processing and are ready to ship. */
    List<Product> availableForPickup();

    List<Transportation> myShipments(User distributor);

    Transportation shipProduct(User distributor, String productCode, String vehicleNumber, String driverName,
                                String driverContact, String gpsCoordinates, LocalDate shippingDate, Long retailerId,
                                String destination, String warehouse);

    void markDelivered(User distributor, Long shipmentId, String deliveryProofPath);
}
