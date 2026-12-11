package com.agroquantumledger.controller;

import com.agroquantumledger.dto.CropDto;
import com.agroquantumledger.dto.FarmDto;
import com.agroquantumledger.dto.HarvestDto;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.FarmerService;
import com.agroquantumledger.service.ProductPurchaseService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/farmer")
public class FarmerController {

    private final FarmerService farmerService;
    private final ProductPurchaseService productPurchaseService;
    private final UserRepository userRepository;

    public FarmerController(FarmerService farmerService, ProductPurchaseService productPurchaseService,
                            UserRepository userRepository) {
        this.farmerService = farmerService;
        this.productPurchaseService = productPurchaseService;
        this.userRepository = userRepository;
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }

    @GetMapping("/farms")
    public String listFarms(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        model.addAttribute("farms", farmerService.myFarms(farmer));
        return "farmer/farms";
    }

    @GetMapping("/farms/new")
    public String newFarmForm(Model model) {
        model.addAttribute("farmDto", new FarmDto());
        return "farmer/farm-form";
    }

    @PostMapping("/farms")
    public String createFarm(Authentication auth, @Valid @ModelAttribute FarmDto farmDto,
                              BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "farmer/farm-form";
        }
        farmerService.registerFarm(currentUser(auth), farmDto);
        return "redirect:/farmer/farms";
    }

    @GetMapping("/crops")
    public String listCrops(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        model.addAttribute("crops", farmerService.myCrops(farmer));
        return "farmer/crops";
    }

    @GetMapping("/crops/new")
    public String newCropForm(Authentication auth, Model model) {
        model.addAttribute("cropDto", new CropDto());
        model.addAttribute("farms", farmerService.myFarms(currentUser(auth)));
        return "farmer/crop-form";
    }

    @PostMapping("/crops")
    public String createCrop(Authentication auth, @Valid @ModelAttribute CropDto cropDto,
                              BindingResult bindingResult, Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("farms", farmerService.myFarms(currentUser(auth)));
            return "farmer/crop-form";
        }
        farmerService.registerCrop(currentUser(auth), cropDto);
        redirectAttributes.addFlashAttribute("successMessage", "Crop registered successfully.");
        return "redirect:/farmer/crops";
    }

    @GetMapping("/harvests")
    public String listHarvests(Authentication auth, Model model) {
        User farmer = currentUser(auth);
        model.addAttribute("harvests", farmerService.myHarvests(farmer));
        return "farmer/harvests";
    }

    @GetMapping("/harvests/new")
    public String newHarvestForm(Authentication auth, Model model) {
        model.addAttribute("harvestDto", new HarvestDto());
        model.addAttribute("crops", farmerService.myCrops(currentUser(auth)));
        return "farmer/harvest-form";
    }

    @PostMapping("/harvests")
    public String createHarvest(Authentication auth, @Valid @ModelAttribute HarvestDto harvestDto,
                                 BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("crops", farmerService.myCrops(currentUser(auth)));
            return "farmer/harvest-form";
        }
        farmerService.recordHarvest(currentUser(auth), harvestDto);
        return "redirect:/farmer/harvests?created=true";
    }

    @GetMapping("/products")
    public String myProducts(Authentication auth, Model model) {
        model.addAttribute("products", farmerService.myProducts(currentUser(auth)));
        return "farmer/products";
    }

    @GetMapping("/purchase-requests")
    public String purchaseRequests(Authentication auth, Model model) {
        model.addAttribute("requests", productPurchaseService.pendingForFarmer(currentUser(auth)));
        return "farmer/purchase-requests";
    }

    @PostMapping("/purchase-requests/{requestId}")
    public String resolvePurchaseRequest(@PathVariable Long requestId,
                                         @RequestParam boolean approved,
                                         Authentication auth,
                                         RedirectAttributes redirectAttributes) {
        productPurchaseService.resolveRequest(currentUser(auth), requestId, approved);
        redirectAttributes.addFlashAttribute("successMessage",
                approved ? "Purchase request approved." : "Purchase request declined.");
        return "redirect:/farmer/purchase-requests";
    }
}
