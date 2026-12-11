package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.entity.*;
import com.agroquantumledger.repository.BlockchainBlockRepository;
import com.agroquantumledger.repository.ProductPurchaseRequestRepository;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductPurchaseServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductPurchaseRequestRepository requestRepository;
    @Mock
    private BlockchainBlockRepository blockchainBlockRepository;
    @Mock
    private BlockchainService blockchainService;
    @Mock
    private NotificationService notificationService;

    private ProductPurchaseServiceImpl service;
    private User farmer;
    private User distributor;
    private Product product;

    @BeforeEach
    void setUp() {
        service = new ProductPurchaseServiceImpl(productRepository, requestRepository, blockchainBlockRepository,
                blockchainService, notificationService, new ObjectMapper());
        farmer = user(1L, "farmer@example.test", Role.FARMER);
        distributor = user(2L, "distributor@example.test", Role.DISTRIBUTOR);
        Farm farm = Farm.builder().farmer(farmer).farmName("Green Farm").build();
        Crop crop = Crop.builder().farm(farm).cropName("Rice").build();
        Harvest harvest = Harvest.builder().crop(crop).batchNumber("BATCH-1").build();
        product = Product.builder()
                .productCode("PRD-BATCH-1")
                .harvest(harvest)
                .currentStage(Product.ProductStage.HARVESTED)
                .currentHolderEmail(farmer.getEmail())
                .build();
        product.setId(3L);
    }

    @Test
    void requestNotifiesOwningFarmerAndStartsPending() {
        when(productRepository.findByProductCode(product.getProductCode())).thenReturn(Optional.of(product));
        when(requestRepository.existsByProduct_IdAndStatus(3L, ProductPurchaseRequest.Status.PENDING))
                .thenReturn(false);
        when(requestRepository.existsByProduct_IdAndStatus(3L, ProductPurchaseRequest.Status.APPROVED))
                .thenReturn(false);
        when(requestRepository.save(any(ProductPurchaseRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductPurchaseRequest request = service.requestPurchase(distributor, product.getProductCode());

        assertThat(request.getProduct()).isEqualTo(product);
        assertThat(request.getFarmer()).isEqualTo(farmer);
        assertThat(request.getDistributor()).isEqualTo(distributor);
        assertThat(request.getStatus()).isEqualTo(ProductPurchaseRequest.Status.PENDING);
        verify(notificationService).notify(eq(farmer), eq("Product purchase approval requested"),
                contains(product.getProductCode()), eq("PURCHASE_REQUEST"));
    }

    @Test
    void farmerApprovalIsRecordedOnChainAndOnlyOneDistributorIsApproved() {
        ProductPurchaseRequest request = ProductPurchaseRequest.builder()
                .product(product)
                .farmer(farmer)
                .distributor(distributor)
                .build();
        request.setId(7L);
        when(requestRepository.findById(7L)).thenReturn(Optional.of(request));
        when(blockchainBlockRepository.countByProductCode(product.getProductCode())).thenReturn(1L);
        when(blockchainService.validateChain()).thenReturn(
                new BlockchainService.ChainValidationResult(true, "valid"));
        when(requestRepository.save(request)).thenReturn(request);
        when(requestRepository.findByProduct_IdAndStatus(3L, ProductPurchaseRequest.Status.PENDING))
                .thenReturn(List.of());

        ProductPurchaseRequest resolved = service.resolveRequest(farmer, 7L, true);

        assertThat(resolved.getStatus()).isEqualTo(ProductPurchaseRequest.Status.APPROVED);
        assertThat(resolved.getResolvedAt()).isNotNull();
        verify(blockchainService).submitTransaction(argThat(transaction ->
                transaction.initiator().equals(farmer)
                        && transaction.transactionType().equals("PURCHASE_APPROVED")
                        && transaction.productCode().equals(product.getProductCode())));
        verify(notificationService).notify(eq(distributor), eq("Purchase request approved"),
                contains("may now receive and process it"), eq("PURCHASE_REQUEST"));
    }

    private User user(Long id, String email, Role role) {
        return User.builder()
                .id(id)
                .email(email)
                .fullName(role.name())
                .mobileNumber("0000000000")
                .password("test")
                .role(role)
                .enabled(true)
                .build();
    }
}
