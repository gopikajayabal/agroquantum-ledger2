package com.agroquantumledger.controller;

import com.agroquantumledger.entity.User;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.CustomerService;
import com.agroquantumledger.service.RetailSaleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;
    private final RetailSaleService retailSaleService;
    private final UserRepository userRepository;

    public CustomerController(CustomerService customerService, RetailSaleService retailSaleService,
                              UserRepository userRepository) {
        this.customerService = customerService;
        this.retailSaleService = retailSaleService;
        this.userRepository = userRepository;
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("products", customerService.searchAvailableProducts(keyword));
        model.addAttribute("keyword", keyword);
        return "customer/search";
    }

    @GetMapping("/sales")
    public String pendingSales(Authentication auth, Model model) {
        model.addAttribute("saleRequests", retailSaleService.pendingForCustomer(currentUser(auth)));
        return "customer/sales";
    }

    @PostMapping("/sales/{requestId}/confirm")
    public String confirmSale(@PathVariable Long requestId, Authentication auth) {
        retailSaleService.confirmSale(currentUser(auth), requestId);
        return "redirect:/customer/sales?confirmed=true";
    }

    @PostMapping("/sales/{requestId}/decline")
    public String declineSale(@PathVariable Long requestId, Authentication auth) {
        retailSaleService.declineSale(currentUser(auth), requestId);
        return "redirect:/customer/sales?declined=true";
    }

    @GetMapping("/feedback/{productCode}")
    public String feedbackForm(@PathVariable String productCode, Model model) {
        model.addAttribute("productCode", productCode);
        model.addAttribute("existingFeedback", customerService.feedbackForProduct(productCode));
        return "customer/feedback-form";
    }

    @PostMapping("/feedback/{productCode}")
    public String submitFeedback(@PathVariable String productCode, Authentication auth,
                                  @RequestParam Integer rating, @RequestParam(required = false) String comment) {
        customerService.submitFeedback(currentUser(auth), productCode, rating, comment);
        return "redirect:/product/trace/" + productCode + "?feedbackSubmitted=true";
    }
}
