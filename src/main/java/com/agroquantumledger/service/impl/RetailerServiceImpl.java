package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.blockchain.TransactionRequest;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.RetailInventory;
import com.agroquantumledger.entity.Transportation;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.exception.BlockchainValidationException;
import com.agroquantumledger.exception.ResourceNotFoundException;
import com.agroquantumledger.repository.BlockchainBlockRepository;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.repository.RetailInventoryRepository;
import com.agroquantumledger.repository.TransportationRepository;
import com.agroquantumledger.service.RetailerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RetailerServiceImpl implements RetailerService {

    private static final Logger log = LoggerFactory.getLogger(RetailerServiceImpl.class);

    private final ProductRepository productRepository;
    private final RetailInventoryRepository retailInventoryRepository;
    private final TransportationRepository transportationRepository;
    private final BlockchainBlockRepository blockchainBlockRepository;
    private final BlockchainService blockchainService;
    private final ObjectMapper objectMapper;

    public RetailerServiceImpl(ProductRepository productRepository, RetailInventoryRepository retailInventoryRepository,
                               TransportationRepository transportationRepository,
                               BlockchainBlockRepository blockchainBlockRepository, BlockchainService blockchainService,
                               ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.retailInventoryRepository = retailInventoryRepository;
        this.transportationRepository = transportationRepository;
        this.blockchainBlockRepository = blockchainBlockRepository;
        this.blockchainService = blockchainService;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Transportation> availableForRetail(User retailer) {
        return transportationRepository.findByRetailer_IdAndDeliveryStatus(retailer.getId(), "DELIVERED");
    }

    @Override
    public List<RetailInventory> myInventory(User retailer) {
        return retailInventoryRepository.findByRetailer_Id(retailer.getId());
    }

    @Override
    @Transactional
    public RetailInventory receiveIntoInventory(User retailer, String productCode, Double sellingPrice,
                                                 Integer stockQuantity, String shelfLocation) {

        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productCode));

        if (product.getCurrentStage() != Product.ProductStage.DISTRIBUTED) {
            throw new BlockchainValidationException(
                    "Product " + productCode + " is at stage " + product.getCurrentStage() + ", not DISTRIBUTED — cannot receive");
        }
        transportationRepository.findByProduct_IdAndRetailer_IdAndDeliveryStatus(
                        product.getId(), retailer.getId(), "DELIVERED")
                .orElseThrow(() -> new BlockchainValidationException(
                        "This delivered shipment is not assigned to your retailer account"));

        long priorBlocks = blockchainBlockRepository.countByProductCode(productCode);
        if (priorBlocks == 0) {
            throw new BlockchainValidationException("No prior blockchain transaction found for product " + productCode);
        }
        BlockchainService.ChainValidationResult validation = blockchainService.validateChain();
        if (!validation.valid()) {
            throw new BlockchainValidationException("Cannot receive: blockchain integrity check failed - " + validation.message());
        }

        RetailInventory inventory = RetailInventory.builder()
                .product(product)
                .retailer(retailer)
                .sellingPrice(sellingPrice)
                .stockQuantity(stockQuantity)
                .shelfLocation(shelfLocation)
                .build();
        RetailInventory saved = retailInventoryRepository.save(inventory);

        product.setCurrentStage(Product.ProductStage.RETAIL);
        product.setCurrentHolderEmail(retailer.getEmail());
        product.setPrice(sellingPrice);
        product.setAvailable(true);
        productRepository.save(product);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sellingPrice", sellingPrice);
        payload.put("stockQuantity", stockQuantity);
        payload.put("shelfLocation", shelfLocation);

        blockchainService.submitTransaction(new TransactionRequest(
                retailer, productCode, product.getHarvest().getBatchNumber(), "RETAIL_RECEIVED", toJson(payload)));

        log.info("Retailer {} received product {} into inventory", retailer.getEmail(), productCode);
        return saved;
    }

    private String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize transaction payload", e);
        }
    }
}
