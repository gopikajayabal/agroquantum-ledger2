package com.agroquantumledger.controller;

import com.agroquantumledger.entity.User;
import com.agroquantumledger.exception.BlockchainValidationException;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.DistributorService;
import com.agroquantumledger.service.ProductPurchaseService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * Distributor module: incoming harvested crops -> process -> ready-to-ship products -> ship -> deliver.
 * Merged from the old separate Processor + Distributor roles.
 */
@Controller
@RequestMapping("/distributor")
public class DistributorController {

    private final DistributorService distributorService;
    private final ProductPurchaseService productPurchaseService;
    private final UserRepository userRepository;

    public DistributorController(DistributorService distributorService, ProductPurchaseService productPurchaseService,
                                 UserRepository userRepository) {
        this.distributorService = distributorService;
        this.productPurchaseService = productPurchaseService;
        this.userRepository = userRepository;
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }

    // ---- Processing stage ----

    @GetMapping("/incoming")
    public String incoming(Authentication auth, Model model) {
        model.addAttribute("products", distributorService.incomingProducts());
        model.addAttribute("purchaseRequests", productPurchaseService.requestsByDistributor(currentUser(auth)));
        return "distributor/incoming";
    }

    @PostMapping("/purchase-requests/{productCode}")
    public String requestPurchase(@PathVariable String productCode, Authentication auth,
                                  RedirectAttributes redirectAttributes) {
        try {
            productPurchaseService.requestPurchase(currentUser(auth), productCode);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Purchase approval request sent to the farmer.");
        } catch (BlockchainValidationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/distributor/incoming";
    }

    @GetMapping("/processing-records")
    public String processingRecords(Authentication auth, Model model) {
        model.addAttribute("records", distributorService.myProcessingRecords(currentUser(auth)));
        return "distributor/processing-records";
    }

    @GetMapping("/process/{productCode}")
    public String processForm(@PathVariable String productCode, Model model) {
        model.addAttribute("productCode", productCode);
        return "distributor/process-form";
    }

    @PostMapping("/process/{productCode}")
    public String process(@PathVariable String productCode, Authentication auth,
                           @RequestParam(defaultValue = "false") boolean cleaningDone,
                           @RequestParam(defaultValue = "false") boolean sortingDone,
                           @RequestParam String packagingType,
                           @RequestParam String qualityTestResult,
                           @RequestParam LocalDate expiryDate,
                           @RequestParam String storageInformation,
                           Model model) {
        try {
            distributorService.processProduct(currentUser(auth), productCode, cleaningDone, sortingDone,
                    packagingType, qualityTestResult, expiryDate, storageInformation);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("productCode", productCode);
            return "distributor/process-form";
        }
        return "redirect:/distributor/processing-records?processed=true";
    }

    // ---- Shipping stage ----

    @GetMapping("/available")
    public String available(Model model) {
        model.addAttribute("products", distributorService.availableForPickup());
        return "distributor/available";
    }

    @GetMapping("/shipments")
    public String shipments(Authentication auth, Model model) {
        model.addAttribute("shipments", distributorService.myShipments(currentUser(auth)));
        return "distributor/shipments";
    }

    @GetMapping("/ship/{productCode}")
    public String shipForm(@PathVariable String productCode, Model model) {
        prepareShipForm(productCode, model);
        return "distributor/ship-form";
    }

    @PostMapping("/ship/{productCode}")
    public String ship(@PathVariable String productCode, Authentication auth,
                        @RequestParam String vehicleNumber, @RequestParam String driverName,
                        @RequestParam String driverContact, @RequestParam(required = false) String gpsCoordinates,
                        @RequestParam LocalDate shippingDate, @RequestParam Long retailerId, @RequestParam String destination,
                        @RequestParam String warehouse, Model model) {
        try {
            distributorService.shipProduct(currentUser(auth), productCode, vehicleNumber, driverName,
                    driverContact, gpsCoordinates, shippingDate, retailerId, destination, warehouse);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            prepareShipForm(productCode, model);
            return "distributor/ship-form";
        }
        return "redirect:/distributor/shipments?shipped=true";
    }

    private void prepareShipForm(String productCode, Model model) {
        model.addAttribute("productCode", productCode);
        model.addAttribute("retailers", userRepository.findByRoleAndEnabledTrueAndApprovedTrue(Role.RETAILER));
    }

    @PostMapping("/deliver/{shipmentId}")
    public String markDelivered(@PathVariable Long shipmentId, Authentication auth) {
        distributorService.markDelivered(currentUser(auth), shipmentId, null);
        return "redirect:/distributor/shipments?delivered=true";
    }
}
