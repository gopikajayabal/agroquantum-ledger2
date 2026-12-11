package com.agroquantumledger.dashboard;

import com.agroquantumledger.blockchain.BlockchainService;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.repository.BlockchainBlockRepository;
import com.agroquantumledger.repository.ProductRepository;
import com.agroquantumledger.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final BlockchainBlockRepository blockchainBlockRepository;
    private final BlockchainService blockchainService;

    public DashboardService(UserRepository userRepository, ProductRepository productRepository,
                             BlockchainBlockRepository blockchainBlockRepository, BlockchainService blockchainService) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.blockchainBlockRepository = blockchainBlockRepository;
        this.blockchainService = blockchainService;
    }

    public DashboardStats adminStats() {
        return new DashboardStats(
                userRepository.count(),
                userRepository.findByRole(Role.FARMER).size(),
                userRepository.findByRole(Role.DISTRIBUTOR).size(),
                userRepository.findByRole(Role.RETAILER).size(),
                userRepository.findByRole(Role.CUSTOMER).size(),
                userRepository.findByApprovedFalse().size(),
                productRepository.count(),
                blockchainBlockRepository.count(),
                blockchainService.validateChain().valid()
        );
    }
}
