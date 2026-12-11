package com.agroquantumledger.controller;

import com.agroquantumledger.dashboard.DashboardService;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.NotificationService;
import com.agroquantumledger.service.RetailSaleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final RetailSaleService retailSaleService;

    public DashboardController(DashboardService dashboardService, UserRepository userRepository,
                                NotificationService notificationService, RetailSaleService retailSaleService) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.retailSaleService = retailSaleService;
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("stats", dashboardService.adminStats());
        return "admin/dashboard";
    }

    @GetMapping("/farmer/dashboard")
    public String farmerDashboard(Authentication authentication, Model model) {
        addUserAndNotifications(authentication, model);
        return "farmer/dashboard";
    }

    @GetMapping("/distributor/dashboard")
    public String distributorDashboard(Authentication authentication, Model model) {
        addUserAndNotifications(authentication, model);
        return "distributor/dashboard";
    }

    @GetMapping("/retailer/dashboard")
    public String retailerDashboard(Authentication authentication, Model model) {
        addUserAndNotifications(authentication, model);
        return "retailer/dashboard";
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard(Authentication authentication, Model model) {
        addUserAndNotifications(authentication, model);
        model.addAttribute("pendingSaleCount",
                retailSaleService.pendingCount(userRepository.findByEmail(authentication.getName()).orElseThrow()));
        return "customer/dashboard";
    }

    private void addUserAndNotifications(Authentication authentication, Model model) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("notifications", notificationService.forUser(user.getId()));
    }
}
