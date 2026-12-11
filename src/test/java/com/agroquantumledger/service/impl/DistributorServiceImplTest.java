package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.entity.Crop;
import com.agroquantumledger.entity.Farm;
import com.agroquantumledger.entity.Harvest;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.ProductPurchaseRequest;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.entity.Transportation;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.exception.BlockchainValidationException;
import com.agroquantumledger.repository.BlockchainBlockRepository;
import com.agroquantumledger.repository.ProcessingRecordRepository;
import com.agroquantumledger.repository.ProductPurchaseRequestRepository;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.repository.TransportationRepository;
import com.agroquantumledger.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DistributorServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductPurchaseRequestRepository purchaseRequestRepository;
    @Mock
    private ProcessingRecordRepository processingRecordRepository;
    @Mock
    private TransportationRepository transportationRepository;
    @Mock
    private BlockchainBlockRepository blockchainBlockRepository;
    @Mock
    private BlockchainService blockchainService;
    @Mock
    private UserRepository userRepository;

    private DistributorServiceImpl service;
    private Product product;
    private User distributor;

    @BeforeEach
    void setUp() {
        service = new DistributorServiceImpl(productRepository, purchaseRequestRepository, processingRecordRepository,
                transportationRepository, blockchainBlockRepository, blockchainService, userRepository,
                new ObjectMapper());
        product = Product.builder()
                .productCode("PRD-BATCH-1")
                .currentStage(Product.ProductStage.HARVESTED)
                .build();
        product.setId(4L);
        distributor = User.builder()
                .id(9L)
                .email("distributor@example.test")
                .fullName("Distributor")
                .mobileNumber("0000000000")
                .password("test")
                .role(Role.DISTRIBUTOR)
                .build();
    }

    @Test
    void processingIsBlockedUntilFarmerApprovesThisDistributor() {
        when(productRepository.findByProductCode("PRD-BATCH-1")).thenReturn(Optional.of(product));
        when(purchaseRequestRepository.existsByProduct_IdAndDistributor_IdAndStatus(
                4L, 9L, ProductPurchaseRequest.Status.APPROVED))
                .thenReturn(false);

        assertThatThrownBy(() -> service.processProduct(distributor, "PRD-BATCH-1", false, false,
                "crate", "passed", null, "warehouse"))
                .isInstanceOf(BlockchainValidationException.class)
                .hasMessageContaining("farmer must approve");
    }

    @Test
    void shipmentIsAssignedToTheSelectedApprovedRetailer() {
        User retailer = User.builder()
                .id(15L)
                .email("retailer@example.test")
                .fullName("Retailer")
                .mobileNumber("0000000000")
                .password("test")
                .role(Role.RETAILER)
                .enabled(true)
                .approved(true)
                .build();
        Farm farm = Farm.builder().farmer(distributor).farmName("Farm").build();
        Crop crop = Crop.builder().farm(farm).cropName("Rice").build();
        Harvest harvest = Harvest.builder().crop(crop).batchNumber("BATCH-1").build();
        product.setCurrentStage(Product.ProductStage.PROCESSED);
        product.setHarvest(harvest);

        when(productRepository.findByProductCode("PRD-BATCH-1")).thenReturn(Optional.of(product));
        when(userRepository.findById(15L)).thenReturn(Optional.of(retailer));
        when(blockchainBlockRepository.countByProductCode("PRD-BATCH-1")).thenReturn(1L);
        when(blockchainService.validateChain())
                .thenReturn(new BlockchainService.ChainValidationResult(true, "valid"));
        when(transportationRepository.save(any(Transportation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transportation shipment = service.shipProduct(distributor, "PRD-BATCH-1", "TRUCK-1", "Driver",
                "0000000000", null, LocalDate.now(), retailer.getId(), "Chennai", "Central warehouse");

        assertThat(shipment.getRetailer()).isEqualTo(retailer);
        assertThat(shipment.getDeliveryStatus()).isEqualTo("IN_TRANSIT");
        verify(blockchainService).submitTransaction(argThat(transaction ->
                transaction.transactionType().equals("SHIPMENT_DISPATCHED")
                        && transaction.transactionDataJson().contains(retailer.getEmail())));
    }
}
