package com.agroquantumledger.blockchain;

import com.agroquantumledger.entity.User;

/**
 * Everything needed to create and append one new block to the chain.
 * {@code transactionDataJson} should be a canonical JSON string describing the
 * business event (e.g. harvest details, processing update, shipment, sale).
 */
public record TransactionRequest(
        User initiator,
        String productCode,
        String batchNumber,
        String transactionType,
        String transactionDataJson
) {
}
