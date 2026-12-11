package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.blockchain.TransactionRequest;
import com.agroquantumledger.entity.*;
import com.agroquantumledger.exception.BlockchainValidationException;
import com.agroquantumledger.exception.ResourceNotFoundException;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.repository.RetailInventoryRepository;
import com.agroquantumledger.repository.RetailSaleRequestRepository;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.NotificationService;
import com.agroquantumledger.service.RetailSaleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class RetailSaleServiceImpl implements RetailSaleService {

    private final RetailInventoryRepository inventoryRepository;
    private final RetailSaleRequestRepository saleRequestRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final BlockchainService blockchainService;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public RetailSaleServiceImpl(RetailInventoryRepository inventoryRepository,
                                 RetailSaleRequestRepository saleRequestRepository,
                                 ProductRepository productRepository,
                                 UserRepository userRepository,
                                 BlockchainService blockchainService,
                                 NotificationService notificationService,
                                 ObjectMapper objectMapper) {
        this.inventoryRepository = inventoryRepository;
        this.saleRequestRepository = saleRequestRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.blockchainService = blockchainService;
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public RetailSaleRequest requestSale(User retailer, @NonNull Long inventoryId, Integer quantity, String customerEmail) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        RetailInventory inventory = inventoryRepository.findByIdForUpdate(inventoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory record not found"));
        if (!inventory.getRetailer().getId().equals(retailer.getId())) {
            throw new SecurityException("You do not own this inventory record");
        }

        Product product = inventory.getProduct();
        if (product.getCurrentStage() != Product.ProductStage.RETAIL
                || !Boolean.TRUE.equals(product.getAvailable())) {
            throw new BlockchainValidationException("Product " + product.getProductCode() + " is not available for sale");
        }
        Integer stockQuantity = inventory.getStockQuantity();
        long reservedQuantity = saleRequestRepository.sumQuantityByInventoryAndStatus(
                inventoryId, RetailSaleRequest.Status.PENDING);
        long availableQuantity = Math.max(0L, (stockQuantity == null ? 0L : stockQuantity) - reservedQuantity);
        if (quantity > availableQuantity) {
            throw new IllegalArgumentException("Only " + availableQuantity + " units are currently available");
        }
        if (inventory.getSellingPrice() == null || !Double.isFinite(inventory.getSellingPrice())
                || inventory.getSellingPrice() < 0) {
            throw new IllegalArgumentException("The inventory item does not have a valid unit price");
        }

        String normalizedEmail = customerEmail == null ? "" : customerEmail.trim();
        User customer = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No registered customer found for that email"));
        if (customer.getRole() != Role.CUSTOMER || !customer.isEnabled()) {
            throw new IllegalArgumentException("The selected account is not an active customer account");
        }

        RetailSaleRequest request = RetailSaleRequest.builder()
                .product(product)
                .inventory(inventory)
                .retailer(retailer)
                .customer(customer)
                .sellingPrice(inventory.getSellingPrice())
                .quantity(quantity)
                .build();
        RetailSaleRequest saved = saleRequestRepository.save(Objects.requireNonNull(request));
        notificationService.notify(customer, "Purchase confirmation required",
                retailer.getFullName() + " is requesting your confirmation for product "
                        + product.getProductCode() + " (" + quantity + " units, total "
                        + request.getTotalPrice().toPlainString() + "). Review it in Purchase confirmations.",
                "PURCHASE");
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RetailSaleRequest> pendingForCustomer(User customer) {
        return saleRequestRepository.findByCustomer_IdAndStatusOrderByRequestedAtDesc(
                customer.getId(), RetailSaleRequest.Status.PENDING);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RetailSaleRequest> forRetailer(User retailer) {
        return saleRequestRepository.findByRetailer_IdOrderByRequestedAtDesc(retailer.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public long pendingCount(User customer) {
        return saleRequestRepository.countByCustomer_IdAndStatus(customer.getId(), RetailSaleRequest.Status.PENDING);
    }

    @Override
    @Transactional
    public void confirmSale(User customer, @NonNull Long requestId) {
        RetailSaleRequest request = findPendingRequestForCustomer(customer, requestId);
        Product product = request.getProduct();
        if (product.getCurrentStage() != Product.ProductStage.RETAIL
                || !Boolean.TRUE.equals(product.getAvailable())) {
            throw new BlockchainValidationException("Product " + product.getProductCode() + " is no longer available");
        }

        if (request.getInventory() == null) {
            product.setCurrentStage(Product.ProductStage.SOLD);
            product.setCurrentHolderEmail(customer.getEmail());
            product.setAvailable(false);
            productRepository.save(product);
        } else {
            RetailInventory inventory = inventoryRepository.findByIdForUpdate(request.getInventory().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Inventory record not found"));
            int remainingStock = inventory.getStockQuantity() == null
                    ? 0 : inventory.getStockQuantity() - request.getQuantity();
            if (remainingStock < 0) {
                throw new BlockchainValidationException("The requested quantity is no longer in stock");
            }
            inventory.setStockQuantity(remainingStock);
            inventoryRepository.save(inventory);

            if (remainingStock == 0) {
                product.setCurrentStage(Product.ProductStage.SOLD);
                product.setCurrentHolderEmail(customer.getEmail());
                product.setAvailable(false);
                productRepository.save(product);
            }
        }

        request.setStatus(RetailSaleRequest.Status.CONFIRMED);
        request.setResolvedAt(LocalDateTime.now());
        saleRequestRepository.save(request);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("soldBy", request.getRetailer().getEmail());
        payload.put("price", request.getTotalPrice());
        payload.put("unitPrice", request.getUnitPrice());
        payload.put("quantity", request.getQuantity());
        payload.put("consumerConfirmed", true);
        blockchainService.submitTransaction(new TransactionRequest(
                customer, product.getProductCode(), product.getHarvest().getBatchNumber(),
                "PRODUCT_SOLD", toJson(payload)));
        notificationService.notify(request.getRetailer(), "Sale confirmed",
                customer.getFullName() + " confirmed the purchase of " + request.getQuantity()
                        + " unit(s) of product " + product.getProductCode() + " for "
                        + request.getTotalPrice().toPlainString() + ".",
                "PURCHASE");
    }

    @Override
    @Transactional
    public void declineSale(User customer, @NonNull Long requestId) {
        RetailSaleRequest request = findPendingRequestForCustomer(customer, requestId);
        request.setStatus(RetailSaleRequest.Status.DECLINED);
        request.setResolvedAt(LocalDateTime.now());
        saleRequestRepository.save(request);
        notificationService.notify(request.getRetailer(), "Sale request declined",
                customer.getFullName() + " declined the sale request for product "
                        + request.getProduct().getProductCode() + ".",
                "PURCHASE");
    }

    private RetailSaleRequest findPendingRequestForCustomer(User customer, @NonNull Long requestId) {
        RetailSaleRequest request = saleRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale request not found"));
        if (!request.getCustomer().getId().equals(customer.getId())) {
            throw new SecurityException("This sale request is not assigned to your account");
        }
        if (request.getStatus() != RetailSaleRequest.Status.PENDING) {
            throw new BlockchainValidationException("This sale request has already been resolved");
        }
        return request;
    }

    private String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize transaction payload", e);
        }
    }
}
