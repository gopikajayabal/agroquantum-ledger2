package com.agroquantumledger.dto;

import com.agroquantumledger.entity.Harvest;
import com.agroquantumledger.entity.Product;

import java.util.List;

public class ProductTraceDto {
    private final Product product;
    private final Harvest harvest;
    private final List<TraceHistoryEntry> blockchainHistory;
    private final boolean chainValid;
    private final boolean authenticityVerified;

    public ProductTraceDto(Product product, Harvest harvest, List<TraceHistoryEntry> blockchainHistory,
                            boolean chainValid, boolean authenticityVerified) {
        this.product = product;
        this.harvest = harvest;
        this.blockchainHistory = blockchainHistory;
        this.chainValid = chainValid;
        this.authenticityVerified = authenticityVerified;
    }

    public Product getProduct() { return product; }
    public Harvest getHarvest() { return harvest; }
    public List<TraceHistoryEntry> getBlockchainHistory() { return blockchainHistory; }
    public boolean isChainValid() { return chainValid; }
    public boolean isAuthenticityVerified() { return authenticityVerified; }
}
