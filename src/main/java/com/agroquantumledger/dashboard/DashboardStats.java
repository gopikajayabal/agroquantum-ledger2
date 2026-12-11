package com.agroquantumledger.dashboard;

public class DashboardStats {
    private final long totalUsers;
    private final long totalFarmers;
    private final long totalDistributors;
    private final long totalRetailers;
    private final long totalCustomers;
    private final long pendingApprovals;
    private final long totalProducts;
    private final long totalBlocks;
    private final boolean blockchainValid;

    public DashboardStats(long totalUsers, long totalFarmers, long totalDistributors,
                           long totalRetailers, long totalCustomers, long pendingApprovals, long totalProducts,
                           long totalBlocks, boolean blockchainValid) {
        this.totalUsers = totalUsers;
        this.totalFarmers = totalFarmers;
        this.totalDistributors = totalDistributors;
        this.totalRetailers = totalRetailers;
        this.totalCustomers = totalCustomers;
        this.pendingApprovals = pendingApprovals;
        this.totalProducts = totalProducts;
        this.totalBlocks = totalBlocks;
        this.blockchainValid = blockchainValid;
    }

    public long getTotalUsers() { return totalUsers; }
    public long getTotalFarmers() { return totalFarmers; }
    public long getTotalDistributors() { return totalDistributors; }
    public long getTotalRetailers() { return totalRetailers; }
    public long getTotalCustomers() { return totalCustomers; }
    public long getPendingApprovals() { return pendingApprovals; }
    public long getTotalProducts() { return totalProducts; }
    public long getTotalBlocks() { return totalBlocks; }
    public boolean isBlockchainValid() { return blockchainValid; }
}
