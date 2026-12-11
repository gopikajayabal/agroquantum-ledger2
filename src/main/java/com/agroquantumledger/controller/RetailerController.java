package com.agroquantumledger.controller;

import com.agroquantumledger.entity.User;
import com.agroquantumledger.entity.RetailInventory;
import com.agroquantumledger.entity.RetailSaleRequest;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.RetailSaleService;
import com.agroquantumledger.service.RetailerService;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/retailer")
public class RetailerController {

    private final RetailerService retailerService;
    private final RetailSaleService retailSaleService;
    private final UserRepository userRepository;

    public RetailerController(RetailerService retailerService, RetailSaleService retailSaleService,
                              UserRepository userRepository) {
        this.retailerService = retailerService;
        this.retailSaleService = retailSaleService;
        this.userRepository = userRepository;
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }

    @GetMapping("/available")
    public String available(Authentication auth, Model model) {
        model.addAttribute("shipments", retailerService.availableForRetail(currentUser(auth)));
        return "retailer/available";
    }

    @GetMapping("/inventory")
    public String inventory(Authentication auth, Model model) {
        User retailer = currentUser(auth);
        List<RetailInventory> inventory = retailerService.myInventory(retailer);
        List<RetailSaleRequest> saleRequests = retailSaleService.forRetailer(retailer);
        Map<Long, Integer> reservedQuantities = new HashMap<>();
        for (RetailSaleRequest request : saleRequests) {
            if (request.getStatus() == RetailSaleRequest.Status.PENDING && request.getInventory() != null) {
                Long inventoryId = request.getInventory().getId();
                reservedQuantities.merge(inventoryId, request.getQuantity(),
                        (current, added) -> current + added);
            }
        }
        Map<Long, Integer> availableQuantities = new HashMap<>();
        for (RetailInventory item : inventory) {
            int stock = item.getStockQuantity() == null ? 0 : item.getStockQuantity();
            int reserved = reservedQuantities.getOrDefault(item.getId(), 0);
            availableQuantities.put(item.getId(), Math.max(0, stock - reserved));
        }
        model.addAttribute("inventory", inventory);
        model.addAttribute("saleRequests", saleRequests);
        model.addAttribute("availableQuantities", availableQuantities);
        return "retailer/inventory";
    }

    @GetMapping("/receive/{productCode}")
    public String receiveForm(@PathVariable String productCode, Model model) {
        model.addAttribute("productCode", productCode);
        return "retailer/receive-form";
    }

    @PostMapping("/receive/{productCode}")
    public String receive(@PathVariable String productCode, Authentication auth,
                           @RequestParam Double sellingPrice, @RequestParam Integer stockQuantity,
                           @RequestParam String shelfLocation, Model model) {
        try {
            retailerService.receiveIntoInventory(currentUser(auth), productCode, sellingPrice, stockQuantity, shelfLocation);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("productCode", productCode);
            return "retailer/receive-form";
        }
        return "redirect:/retailer/inventory?received=true";
    }

    @PostMapping("/sell/{inventoryId}")
    public String requestSale(@PathVariable @NonNull Long inventoryId, Authentication auth,
                              @RequestParam Integer quantity, @RequestParam String customerEmail,
                              RedirectAttributes redirectAttributes) {
        try {
            retailSaleService.requestSale(currentUser(auth), inventoryId, quantity, customerEmail);
            redirectAttributes.addFlashAttribute("requestSent", true);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/retailer/inventory";
    }
}
