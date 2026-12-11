package com.agroquantumledger.controller;

import com.agroquantumledger.service.ProductTraceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ProductController {

    private final ProductTraceService productTraceService;

    public ProductController(ProductTraceService productTraceService) {
        this.productTraceService = productTraceService;
    }

    @GetMapping("/product/trace/{productCode}")
    public String trace(@PathVariable String productCode, Model model) {
        model.addAttribute("trace", productTraceService.trace(productCode));
        return "product/trace";
    }
}
