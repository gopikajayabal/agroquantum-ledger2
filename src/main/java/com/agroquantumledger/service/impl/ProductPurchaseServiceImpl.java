package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.blockchain.TransactionRequest;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.ProductPurchaseRequest;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.exception.BlockchainValidationException;
import com.agroquantumledger.exception.ResourceNotFoundException;
import com.agroquantumledger.repository.BlockchainBlockRepository;
import com.agroquantumledger.repository.ProductPurchaseRequestRepository;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.service.NotificationService;
import com.agroquantumledger.service.ProductPurchaseService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductPurchaseServiceImpl implements ProductPurchaseService {

    private final ProductRepository productRepository;
    private final ProductPurchaseRequestRepository requestRepository;
    private final BlockchainBlockRepository blockchainBlockRepository;
    private final BlockchainService blockchainService;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public ProductPurchaseServiceImpl(ProductRepository productRepository,
                                      ProductPurchaseRequestRepository requestRepository,
                                      BlockchainBlockRepository blockchainBlockRepository,
                                      BlockchainService blockchainService,
                                      NotificationService notificationService,
                                      ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.requestRepository = requestRepository;
        this.blockchainBlockRepository = blockchainBlockRepository;
        this.blockchainService = blockchainService;
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public ProductPurchaseRequest requestPurchase(User distributor, String productCode) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productCode));
        if (product.getCurrentStage() != Product.ProductStage.HARVESTED) {
            throw new BlockchainValidationException("Only harvested products can be requested");
        }

        User farmer = product.getHarvest().getCrop().getFarm().getFarmer();
        if (farmer.getId().equals(distributor.getId())) {
            throw new BlockchainValidationException("You cannot request approval for your own product");
        }
        if (requestRepository.existsByProduct_IdAndStatus(product.getId(), ProductPurchaseRequest.Status.PENDING)
                || requestRepository.existsByProduct_IdAndStatus(product.getId(), ProductPurchaseRequest.Status.APPROVED)) {
            throw new BlockchainValidationException("This product already has a pending or approved purchase request");
        }

        ProductPurchaseRequest request = requestRepository.save(ProductPurchaseRequest.builder()
                .product(product)
                .farmer(farmer)
                .distributor(distributor)
                .build());
        notificationService.notify(farmer, "Product purchase approval requested",
                distributor.getFullName() + " requested approval to buy product " + productCode + ".",
                "PURCHASE_REQUEST");
        return request;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductPurchaseRequest> pendingForFarmer(User farmer) {
        return requestRepository.findByFarmerAndStatus(
                farmer.getId(), ProductPurchaseRequest.Status.PENDING);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductPurchaseRequest> requestsByDistributor(User distributor) {
        return requestRepository.findByDistributor(distributor.getId());
    }

    @Override
    @Transactional
    public ProductPurchaseRequest resolveRequest(User farmer, Long requestId, boolean approved) {
        ProductPurchaseRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found"));
        if (!request.getFarmer().getId().equals(farmer.getId())) {
            throw new SecurityException("You do not own this product");
        }
        if (request.getStatus() != ProductPurchaseRequest.Status.PENDING) {
            throw new BlockchainValidationException("This purchase request has already been resolved");
        }

        Product product = request.getProduct();
        if (product.getCurrentStage() != Product.ProductStage.HARVESTED) {
            throw new BlockchainValidationException("This product is no longer available for approval");
        }

        if (approved) {
            long priorBlocks = blockchainBlockRepository.countByProductCode(product.getProductCode());
            if (priorBlocks == 0) {
                throw new BlockchainValidationException(
                        "No prior blockchain transaction found for product " + product.getProductCode());
            }
            BlockchainService.ChainValidationResult validation = blockchainService.validateChain();
            if (!validation.valid()) {
                throw new BlockchainValidationException(
                        "Cannot approve purchase: blockchain integrity check failed - " + validation.message());
            }
        }

        request.setStatus(approved ? ProductPurchaseRequest.Status.APPROVED : ProductPurchaseRequest.Status.DECLINED);
        request.setResolvedAt(LocalDateTime.now());
        ProductPurchaseRequest saved = requestRepository.save(request);

        if (approved) {
            for (ProductPurchaseRequest other : requestRepository.findByProduct_IdAndStatus(
                    product.getId(), ProductPurchaseRequest.Status.PENDING)) {
                if (!other.getId().equals(request.getId())) {
                    other.setStatus(ProductPurchaseRequest.Status.DECLINED);
                    other.setResolvedAt(LocalDateTime.now());
                    requestRepository.save(other);
                    notificationService.notify(other.getDistributor(), "Purchase request declined",
                            "The farmer approved another distributor's request for product "
                                    + product.getProductCode() + ".",
                            "PURCHASE_REQUEST");
                }
            }

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("farmer", farmer.getEmail());
            payload.put("distributor", request.getDistributor().getEmail());
            payload.put("decision", "APPROVED");
            blockchainService.submitTransaction(new TransactionRequest(
                    farmer, product.getProductCode(), product.getHarvest().getBatchNumber(),
                    "PURCHASE_APPROVED", toJson(payload)));
        }

        notificationService.notify(request.getDistributor(),
                approved ? "Purchase request approved" : "Purchase request declined",
                "Your request for product " + product.getProductCode()
                        + (approved ? " was approved. You may now receive and process it." : " was declined."),
                "PURCHASE_REQUEST");
        return saved;
    }

    private String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize purchase approval", e);
        }
    }
}
