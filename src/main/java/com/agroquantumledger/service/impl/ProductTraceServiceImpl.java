package com.agroquantumledger.service.impl;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.dto.ProductTraceDto;
import com.agroquantumledger.dto.TraceHistoryEntry;
import com.agroquantumledger.entity.BlockchainBlock;
import com.agroquantumledger.entity.Product;
import com.agroquantumledger.exception.ResourceNotFoundException;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.service.ProductTraceService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ProductTraceServiceImpl implements ProductTraceService {

    private static final Logger log = LoggerFactory.getLogger(ProductTraceServiceImpl.class);
    private static final List<String> HIDDEN_FIELD_PARTS = List.of(
            "hash", "signature", "publickey", "privatekey", "nonce", "ciphertext", "encapsulation", "secret", "iv"
    );

    private final ProductRepository productRepository;
    private final BlockchainService blockchainService;
    private final ObjectMapper objectMapper;

    public ProductTraceServiceImpl(ProductRepository productRepository, BlockchainService blockchainService,
                                   ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.blockchainService = blockchainService;
        this.objectMapper = objectMapper;
    }

    @Override
    public ProductTraceDto trace(String productCode) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("No product found for code " + productCode));

        List<BlockchainBlock> history = blockchainService.getHistoryForProduct(productCode);
        List<TraceHistoryEntry> readableHistory = history.stream()
                .map(this::toHistoryEntry)
                .toList();
        BlockchainService.ChainValidationResult validation = blockchainService.validateChain();

        boolean authenticityVerified = !history.isEmpty() && validation.valid();

        return new ProductTraceDto(
                product,
                product.getHarvest(),
                readableHistory,
                validation.valid(),
                authenticityVerified
        );
    }

    private TraceHistoryEntry toHistoryEntry(BlockchainBlock block) {
        String payload = block.isPayloadEncrypted()
                ? block.getDecryptedTransactionData()
                : block.getTransactionData();
        List<TraceHistoryEntry.TraceDetail> details = readDetails(block, payload);
        return new TraceHistoryEntry(
                block.getTimestamp(),
                humanize(block.getTransactionType()),
                block.getUser() != null ? block.getUser().getFullName() : "Unknown user",
                block.getUserRole() != null ? block.getUserRole().name() : "Unknown role",
                block.isPayloadEncrypted(),
                details,
                !details.isEmpty()
        );
    }

    private List<TraceHistoryEntry.TraceDetail> readDetails(BlockchainBlock block, String payload) {
        if (payload == null || payload.isBlank()) {
            return List.of();
        }
        try {
            JsonNode root = objectMapper.readTree(payload);
            if (root == null || !root.isObject()) {
                return List.of();
            }
            List<TraceHistoryEntry.TraceDetail> details = new ArrayList<>();
            root.fields().forEachRemaining(field -> addDetail(details, field.getKey(), field.getValue()));
            return details;
        } catch (JsonProcessingException e) {
            log.warn("Could not format transaction details for block #{}: {}", block.getBlockId(), e.getMessage());
            return List.of();
        }
    }

    private void addDetail(List<TraceHistoryEntry.TraceDetail> details, String key, JsonNode value) {
        String normalizedKey = key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        if (HIDDEN_FIELD_PARTS.stream().anyMatch(normalizedKey::contains) || value == null || value.isNull()) {
            return;
        }
        if (value.isObject()) {
            value.fields().forEachRemaining(field -> addDetail(details, key + "." + field.getKey(), field.getValue()));
            return;
        }
        if (value.isArray()) {
            List<String> values = new ArrayList<>();
            value.forEach(item -> {
                if (item.isValueNode() && !item.isNull()) {
                    values.add(formatValue(item));
                }
            });
            if (!values.isEmpty()) {
                details.add(new TraceHistoryEntry.TraceDetail(humanize(key), String.join(", ", values)));
            }
            return;
        }
        details.add(new TraceHistoryEntry.TraceDetail(humanize(key), formatValue(value)));
    }

    private String formatValue(JsonNode value) {
        if (value.isBoolean()) {
            return value.asBoolean() ? "Yes" : "No";
        }
        return value.asText();
    }

    private String humanize(String key) {
        if (key == null) {
            return "";
        }
        String label = key.replaceAll("([a-z0-9])([A-Z])", "$1 $2")
                .replace('.', ' ')
                .replace('_', ' ')
                .replace('-', ' ')
                .toLowerCase(Locale.ROOT);
        return label.isEmpty() ? label : Character.toUpperCase(label.charAt(0)) + label.substring(1);
    }
}
