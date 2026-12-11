package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.blockchain.TransactionRequest;
import com.agroquantumledger.entity.ProcessingRecord;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.ProductPurchaseRequest;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.entity.Transportation;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.exception.BlockchainValidationException;
import com.agroquantumledger.exception.ResourceNotFoundException;
import com.agroquantumledger.repository.BlockchainBlockRepository;
import com.agroquantumledger.repository.ProcessingRecordRepository;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.repository.ProductPurchaseRequestRepository;
import com.agroquantumledger.repository.TransportationRepository;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.DistributorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Distributor module. Merged from the old two-role Processor + Distributor split:
 * a distributor now both processes incoming harvested crops (cleaning/sorting/packaging)
 * and ships the processed product on to retail. Two sequential stages, one role.
 */
@Service
public class DistributorServiceImpl implements DistributorService {

    private static final Logger log = LoggerFactory.getLogger(DistributorServiceImpl.class);

    private final ProductRepository productRepository;
    private final ProductPurchaseRequestRepository purchaseRequestRepository;
    private final ProcessingRecordRepository processingRecordRepository;
    private final TransportationRepository transportationRepository;
    private final UserRepository userRepository;
    private final BlockchainBlockRepository blockchainBlockRepository;
    private final BlockchainService blockchainService;
    private final ObjectMapper objectMapper;

    public DistributorServiceImpl(ProductRepository productRepository,
                                   ProductPurchaseRequestRepository purchaseRequestRepository,
                                   ProcessingRecordRepository processingRecordRepository,
                                   TransportationRepository transportationRepository,
                                   BlockchainBlockRepository blockchainBlockRepository, BlockchainService blockchainService,
                                   UserRepository userRepository, ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.processingRecordRepository = processingRecordRepository;
        this.transportationRepository = transportationRepository;
        this.userRepository = userRepository;
        this.blockchainBlockRepository = blockchainBlockRepository;
        this.blockchainService = blockchainService;
        this.objectMapper = objectMapper;
    }

    // ---- Processing stage (formerly ProcessorService) ----

    @Override
    public List<Product> incomingProducts() {
        return productRepository.findByCurrentStage(Product.ProductStage.HARVESTED);
    }

    @Override
    public List<ProcessingRecord> myProcessingRecords(User distributor) {
        return processingRecordRepository.findByProcessor_Id(distributor.getId());
    }

    @Override
    @Transactional
    public ProcessingRecord processProduct(User distributor, String productCode, boolean cleaningDone, boolean sortingDone,
                                            String packagingType, String qualityTestResult, LocalDate expiryDate,
                                            String storageInformation) {

        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productCode));

        if (product.getCurrentStage() != Product.ProductStage.HARVESTED) {
            throw new BlockchainValidationException(
                    "Product " + productCode + " is at stage " + product.getCurrentStage() + ", not HARVESTED — cannot process");
        }
        if (!purchaseRequestRepository.existsByProduct_IdAndDistributor_IdAndStatus(
                product.getId(), distributor.getId(), ProductPurchaseRequest.Status.APPROVED)) {
            throw new BlockchainValidationException(
                    "The farmer must approve your purchase request before you can process this product");
        }

        verifyPriorChain(productCode, "process");

        ProcessingRecord record = ProcessingRecord.builder()
                .product(product)
                .processor(distributor)
                .cleaningDone(cleaningDone)
                .sortingDone(sortingDone)
                .packagingType(packagingType)
                .qualityTestResult(qualityTestResult)
                .expiryDate(expiryDate)
                .storageInformation(storageInformation)
                .build();
        ProcessingRecord saved = processingRecordRepository.save(record);

        product.setCurrentStage(Product.ProductStage.PROCESSED);
        product.setCurrentHolderEmail(distributor.getEmail());
        productRepository.save(product);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("cleaningDone", cleaningDone);
        payload.put("sortingDone", sortingDone);
        payload.put("packagingType", packagingType);
        payload.put("qualityTestResult", qualityTestResult);
        payload.put("expiryDate", String.valueOf(expiryDate));

        blockchainService.submitTransaction(new TransactionRequest(
                distributor, productCode, product.getHarvest().getBatchNumber(), "PROCESSING_UPDATE", toJson(payload)));

        log.info("Distributor {} processed product {}", distributor.getEmail(), productCode);
        return saved;
    }

    // ---- Shipping stage (original DistributorService) ----

    @Override
    public List<Product> availableForPickup() {
        return productRepository.findByCurrentStage(Product.ProductStage.PROCESSED);
    }

    @Override
    public List<Transportation> myShipments(User distributor) {
        return transportationRepository.findByDistributor_Id(distributor.getId());
    }

    @Override
    @Transactional
    public Transportation shipProduct(User distributor, String productCode, String vehicleNumber, String driverName,
                                       String driverContact, String gpsCoordinates, LocalDate shippingDate,
                                       Long retailerId, String destination, String warehouse) {

        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productCode));
        User retailer = userRepository.findById(retailerId)
                .orElseThrow(() -> new ResourceNotFoundException("Retailer not found"));
        if (retailer.getRole() != Role.RETAILER || !retailer.isEnabled() || !retailer.isApproved()) {
            throw new BlockchainValidationException("Select an active, approved retailer for this shipment");
        }

        if (product.getCurrentStage() != Product.ProductStage.PROCESSED) {
            throw new BlockchainValidationException(
                    "Product " + productCode + " is at stage " + product.getCurrentStage() + ", not PROCESSED — cannot ship");
        }

        verifyPriorChain(productCode, "ship");

        Transportation transportation = Transportation.builder()
                .product(product)
                .distributor(distributor)
                .retailer(retailer)
                .vehicleNumber(vehicleNumber)
                .driverName(driverName)
                .driverContact(driverContact)
                .gpsCoordinates(gpsCoordinates)
                .shippingDate(shippingDate)
                .destination(destination)
                .warehouse(warehouse)
                .deliveryStatus("IN_TRANSIT")
                .build();
        Transportation saved = transportationRepository.save(transportation);

        product.setCurrentStage(Product.ProductStage.IN_TRANSIT);
        product.setCurrentHolderEmail(distributor.getEmail());
        productRepository.save(product);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("vehicleNumber", vehicleNumber);
        payload.put("driverName", driverName);
        payload.put("gpsCoordinates", gpsCoordinates);
        payload.put("destination", destination);
        payload.put("warehouse", warehouse);
        payload.put("retailerEmail", retailer.getEmail());
        payload.put("retailerName", retailer.getFullName());
        payload.put("shippingDate", String.valueOf(shippingDate));

        blockchainService.submitTransaction(new TransactionRequest(
                distributor, productCode, product.getHarvest().getBatchNumber(), "SHIPMENT_DISPATCHED", toJson(payload)));

        log.info("Distributor {} shipped product {}", distributor.getEmail(), productCode);
        return saved;
    }

    @Override
    @Transactional
    public void markDelivered(User distributor, Long shipmentId, String deliveryProofPath) {
        Transportation shipment = transportationRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        if (!shipment.getDistributor().getId().equals(distributor.getId())) {
            throw new SecurityException("You do not own this shipment");
        }
        if ("DELIVERED".equals(shipment.getDeliveryStatus())) {
            throw new BlockchainValidationException("Shipment " + shipmentId + " is already marked delivered");
        }

        shipment.setDeliveryStatus("DELIVERED");
        shipment.setDeliveryProofPath(deliveryProofPath);
        transportationRepository.save(shipment);

        Product product = shipment.getProduct();
        product.setCurrentStage(Product.ProductStage.DISTRIBUTED);
        productRepository.save(product);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("deliveryStatus", "DELIVERED");
        payload.put("warehouse", shipment.getWarehouse());
        payload.put("retailerEmail", shipment.getRetailer() != null ? shipment.getRetailer().getEmail() : null);

        blockchainService.submitTransaction(new TransactionRequest(
                distributor, product.getProductCode(), product.getHarvest().getBatchNumber(),
                "SHIPMENT_DELIVERED", toJson(payload)));
    }

    private void verifyPriorChain(String productCode, String action) {
        long priorBlocks = blockchainBlockRepository.countByProductCode(productCode);
        if (priorBlocks == 0) {
            throw new BlockchainValidationException("No prior blockchain transaction found for product " + productCode);
        }
        BlockchainService.ChainValidationResult validation = blockchainService.validateChain();
        if (!validation.valid()) {
            throw new BlockchainValidationException("Cannot " + action + ": blockchain integrity check failed - " + validation.message());
        }
    }

    private String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize transaction payload", e);
        }
    }
}
