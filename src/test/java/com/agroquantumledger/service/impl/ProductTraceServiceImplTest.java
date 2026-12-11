package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.dto.ProductTraceDto;
import com.agroquantumledger.entity.BlockchainBlock;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductTraceServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private BlockchainService blockchainService;

    private ProductTraceServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ProductTraceServiceImpl(productRepository, blockchainService, new ObjectMapper());
    }

    @Test
    void traceFormatsPayloadFieldsAndOmitsHashValues() {
        BlockchainBlock block = block(false, "{\"cropName\":\"Rice\",\"qualityGrade\":\"A\","
                + "\"currentHash\":\"private-hash\",\"quantityKg\":10}");
        when(productRepository.findByProductCode("PRODUCT-1")).thenReturn(Optional.of(mock(Product.class)));
        when(blockchainService.getHistoryForProduct("PRODUCT-1")).thenReturn(List.of(block));
        when(blockchainService.validateChain()).thenReturn(new BlockchainService.ChainValidationResult(true, "valid"));

        ProductTraceDto trace = service.trace("PRODUCT-1");

        assertThat(trace.getBlockchainHistory().get(0).getDetails())
                .extracting("label", "value")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Crop name", "Rice"),
                        org.assertj.core.groups.Tuple.tuple("Quality grade", "A"),
                        org.assertj.core.groups.Tuple.tuple("Quantity kg", "10"));
        assertThat(trace.getBlockchainHistory().get(0).getDetails())
                .extracting("value")
                .doesNotContain("private-hash");
    }

    @Test
    void encryptedPayloadWithoutDecryptionIsNotShownAsRawData() {
        BlockchainBlock block = block(true, "encoded-ciphertext");
        block.setDecryptedTransactionData(null);
        when(productRepository.findByProductCode("PRODUCT-2")).thenReturn(Optional.of(mock(Product.class)));
        when(blockchainService.getHistoryForProduct("PRODUCT-2")).thenReturn(List.of(block));
        when(blockchainService.validateChain()).thenReturn(new BlockchainService.ChainValidationResult(true, "valid"));

        ProductTraceDto trace = service.trace("PRODUCT-2");

        assertThat(trace.getBlockchainHistory().get(0).isDetailsAvailable()).isFalse();
        assertThat(trace.getBlockchainHistory().get(0).getDetails()).isEmpty();
    }

    private BlockchainBlock block(boolean encrypted, String payload) {
        User actor = User.builder()
                .fullName("Test Farmer")
                .email("farmer@example.test")
                .mobileNumber("0000000000")
                .password("test")
                .role(Role.FARMER)
                .build();
        BlockchainBlock block = BlockchainBlock.builder()
                .timestamp(LocalDateTime.of(2026, 12, 4, 12, 0))
                .user(actor)
                .userRole(Role.FARMER)
                .transactionType("HARVEST_REGISTERED")
                .transactionData(payload)
                .payloadEncrypted(encrypted)
                .build();
        block.setBlockId(1L);
        return block;
    }
}
