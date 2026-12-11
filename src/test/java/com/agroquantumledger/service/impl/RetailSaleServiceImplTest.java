package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.blockchain.TransactionRequest;
import com.agroquantumledger.entity.*;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.repository.RetailInventoryRepository;
import com.agroquantumledger.repository.RetailSaleRequestRepository;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RetailSaleServiceImplTest {

    @Mock
    private RetailInventoryRepository inventoryRepository;
    @Mock
    private RetailSaleRequestRepository saleRequestRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BlockchainService blockchainService;
    @Mock
    private NotificationService notificationService;

    private RetailSaleServiceImpl service;
    private User retailer;
    private User customer;
    private Product product;
    private RetailInventory inventory;

    @BeforeEach
    void setUp() {
        service = new RetailSaleServiceImpl(inventoryRepository, saleRequestRepository, productRepository,
                userRepository, blockchainService, notificationService, new ObjectMapper());
        retailer = user(1L, "retailer@example.test", Role.RETAILER);
        customer = user(2L, "customer@example.test", Role.CUSTOMER);
        Harvest harvest = Harvest.builder().batchNumber("BATCH-1").build();
        product = Product.builder()
                .productCode("PRODUCT-1")
                .harvest(harvest)
                .currentStage(Product.ProductStage.RETAIL)
                .available(true)
                .build();
        product.setId(3L);
        inventory = RetailInventory.builder()
                .product(product)
                .retailer(retailer)
                .sellingPrice(12.5)
                .stockQuantity(10)
                .build();
        inventory.setId(4L);
    }

    @Test
    void requestingSaleNotifiesCustomerButDoesNotMarkProductSold() {
        when(inventoryRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(inventory));
        when(saleRequestRepository.sumQuantityByInventoryAndStatus(4L, RetailSaleRequest.Status.PENDING))
                .thenReturn(0L);
        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(saleRequestRepository.save(any(RetailSaleRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RetailSaleRequest request = service.requestSale(retailer, 4L, 2, " customer@example.test ");

        assertThat(request.getCustomer()).isEqualTo(customer);
        assertThat(request.getInventory()).isEqualTo(inventory);
        assertThat(request.getQuantity()).isEqualTo(2);
        assertThat(request.getTotalPrice()).isEqualByComparingTo("25.00");
        assertThat(request.getStatus()).isEqualTo(RetailSaleRequest.Status.PENDING);
        assertThat(product.getCurrentStage()).isEqualTo(Product.ProductStage.RETAIL);
        assertThat(product.getAvailable()).isTrue();
        verify(notificationService).notify(eq(customer), eq("Purchase confirmation required"),
                contains("PRODUCT-1"), eq("PURCHASE"));
        verifyNoInteractions(blockchainService);
    }

    @Test
    void requestingSaleCannotExceedUnreservedStock() {
        when(inventoryRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(inventory));
        when(saleRequestRepository.sumQuantityByInventoryAndStatus(4L, RetailSaleRequest.Status.PENDING))
                .thenReturn(8L);

        assertThatThrownBy(() -> service.requestSale(retailer, 4L, 3, customer.getEmail()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only 2 units");

        verify(saleRequestRepository, never()).save(any(RetailSaleRequest.class));
    }

    @Test
    void multipleCustomersCanReserveSeparateQuantitiesFromTheSameInventory() {
        User secondCustomer = user(3L, "second@example.test", Role.CUSTOMER);
        when(inventoryRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(inventory));
        when(saleRequestRepository.sumQuantityByInventoryAndStatus(4L, RetailSaleRequest.Status.PENDING))
                .thenReturn(0L, 2L);
        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(userRepository.findByEmail(secondCustomer.getEmail())).thenReturn(Optional.of(secondCustomer));
        when(saleRequestRepository.save(any(RetailSaleRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RetailSaleRequest firstRequest = service.requestSale(retailer, 4L, 2, customer.getEmail());
        RetailSaleRequest secondRequest = service.requestSale(retailer, 4L, 1, secondCustomer.getEmail());

        assertThat(firstRequest.getCustomer()).isEqualTo(customer);
        assertThat(secondRequest.getCustomer()).isEqualTo(secondCustomer);
        assertThat(secondRequest.getQuantity()).isEqualTo(1);
        assertThat(inventory.getStockQuantity()).isEqualTo(10);
    }

    @Test
    void confirmingPartialQuantityDeductsStockAndKeepsProductAvailable() {
        inventory.setStockQuantity(3);
        RetailSaleRequest request = RetailSaleRequest.builder()
                .product(product)
                .inventory(inventory)
                .retailer(retailer)
                .customer(customer)
                .sellingPrice(12.5)
                .quantity(2)
                .build();
        request.setId(6L);
        when(saleRequestRepository.findById(6L)).thenReturn(Optional.of(request));
        when(inventoryRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(inventory));

        service.confirmSale(customer, 6L);

        assertThat(inventory.getStockQuantity()).isEqualTo(1);
        assertThat(product.getCurrentStage()).isEqualTo(Product.ProductStage.RETAIL);
        assertThat(product.getAvailable()).isTrue();
        assertThat(request.getStatus()).isEqualTo(RetailSaleRequest.Status.CONFIRMED);
        verifyNoInteractions(productRepository);

        ArgumentCaptor<TransactionRequest> transaction = ArgumentCaptor.forClass(TransactionRequest.class);
        verify(blockchainService).submitTransaction(transaction.capture());
        assertThat(transaction.getValue().transactionDataJson()).contains("\"quantity\":2");
        assertThat(transaction.getValue().transactionDataJson()).contains("\"price\":25.00");

        RetailSaleRequest finalRequest = RetailSaleRequest.builder()
                .product(product)
                .inventory(inventory)
                .retailer(retailer)
                .customer(customer)
                .sellingPrice(12.5)
                .quantity(1)
                .build();
        finalRequest.setId(7L);
        when(saleRequestRepository.findById(7L)).thenReturn(Optional.of(finalRequest));

        service.confirmSale(customer, 7L);

        assertThat(inventory.getStockQuantity()).isZero();
        assertThat(product.getCurrentStage()).isEqualTo(Product.ProductStage.SOLD);
        assertThat(product.getAvailable()).isFalse();
    }

    @Test
    void onlyCustomerConfirmationMarksProductSoldAndWritesSaleBlock() {
        RetailSaleRequest request = RetailSaleRequest.builder()
                .product(product)
                .retailer(retailer)
                .customer(customer)
                .sellingPrice(12.5)
                .build();
        request.setId(5L);
        when(saleRequestRepository.findById(5L)).thenReturn(Optional.of(request));

        service.confirmSale(customer, 5L);

        assertThat(product.getCurrentStage()).isEqualTo(Product.ProductStage.SOLD);
        assertThat(product.getCurrentHolderEmail()).isEqualTo(customer.getEmail());
        assertThat(product.getAvailable()).isFalse();
        assertThat(request.getStatus()).isEqualTo(RetailSaleRequest.Status.CONFIRMED);

        ArgumentCaptor<TransactionRequest> transaction = ArgumentCaptor.forClass(TransactionRequest.class);
        verify(blockchainService).submitTransaction(transaction.capture());
        assertThat(transaction.getValue().initiator()).isEqualTo(customer);
        assertThat(transaction.getValue().transactionType()).isEqualTo("PRODUCT_SOLD");
        assertThat(transaction.getValue().transactionDataJson()).contains("\"consumerConfirmed\":true");
    }

    private User user(Long id, String email, Role role) {
        User user = User.builder()
                .id(id)
                .email(email)
                .fullName(role.name())
                .mobileNumber("0000000000")
                .password("test")
                .role(role)
                .enabled(true)
                .build();
        return user;
    }
}
