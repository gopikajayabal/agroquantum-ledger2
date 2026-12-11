package com.agroquantumledger.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/home")
    public String homeAlias() {
        return "home";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/services")
    public String services(Model model) {
        model.addAttribute("services", List.of(
                "Farm & Crop Registration", "Harvest Traceability", "Processing & Quality Testing",
                "Distribution & GPS Tracking", "Retail Inventory Management", "Customer Verification Portal",
                "Blockchain Explorer", "Fraud Detection", "PDF & Excel Reporting"
        ));
        return "services";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @GetMapping("/error/403")
    public String forbidden() {
        return "error/403";
    }
}
