package com.agroquantumledger.controller;

import com.agroquantumledger.blockchain.BlockchainService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class BlockchainController {

    private final BlockchainService blockchainService;

    public BlockchainController(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    @GetMapping("/admin/blockchain")
    public String explorer(Model model) {
        model.addAttribute("blocks", blockchainService.getFullChain());
        model.addAttribute("validation", blockchainService.validateChain());
        return "admin/blockchain-explorer";
    }

    @GetMapping("/admin/blockchain/product/{productCode}")
    public String productHistory(@PathVariable String productCode, Model model) {
        model.addAttribute("productCode", productCode);
        model.addAttribute("blocks", blockchainService.getHistoryForProduct(productCode));
        return "admin/blockchain-product-history";
    }

    @GetMapping("/api/blockchain/validate")
    @ResponseBody
    public BlockchainService.ChainValidationResult validateChainApi() {
        return blockchainService.validateChain();
    }
}
