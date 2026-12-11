package com.agroquantumledger.controller;

import com.agroquantumledger.dto.ChangePasswordRequest;
import com.agroquantumledger.dto.RegisterRequest;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.exception.DuplicateResourceException;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthenticationController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthenticationController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @GetMapping("/register")
    public String chooseRegisterRole() {
        return "auth/register-choose";
    }

    @GetMapping("/register/farmer")
    public String showFarmerRegisterForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register-farmer";
    }

    @PostMapping("/register/farmer")
    public String registerFarmer(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                                  BindingResult bindingResult, Model model) {
        request.setRole(Role.FARMER.name());
        if (bindingResult.hasErrors()) {
            return "auth/register-farmer";
        }
        if (!request.passwordsMatch()) {
            model.addAttribute("errorMessage", "Password and confirm password do not match");
            return "auth/register-farmer";
        }
        try {
            authService.register(request);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register-farmer";
        }
        return "redirect:/login?registered=true";
    }

    @GetMapping("/register/customer")
    public String showCustomerRegisterForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register-customer";
    }

    @PostMapping("/register/customer")
    public String registerCustomer(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                                    BindingResult bindingResult, Model model) {
        request.setRole(Role.CUSTOMER.name());
        if (bindingResult.hasErrors()) {
            return "auth/register-customer";
        }
        if (!request.passwordsMatch()) {
            model.addAttribute("errorMessage", "Password and confirm password do not match");
            return "auth/register-customer";
        }
        try {
            authService.register(request);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register-customer";
        }
        return "redirect:/login?registered=true";
    }

    @GetMapping("/register/distributor")
    public String showDistributorRegisterForm(Model model) {
        return showBusinessRegisterForm(model, Role.DISTRIBUTOR);
    }

    @PostMapping("/register/distributor")
    public String registerDistributor(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                                      BindingResult bindingResult, Model model) {
        return registerBusiness(request, bindingResult, model, Role.DISTRIBUTOR);
    }

    @GetMapping("/register/retailer")
    public String showRetailerRegisterForm(Model model) {
        return showBusinessRegisterForm(model, Role.RETAILER);
    }

    @PostMapping("/register/retailer")
    public String registerRetailer(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                                   BindingResult bindingResult, Model model) {
        return registerBusiness(request, bindingResult, model, Role.RETAILER);
    }

    private String showBusinessRegisterForm(Model model, Role role) {
        model.addAttribute("registerRequest", new RegisterRequest());
        model.addAttribute("accountType", role == Role.DISTRIBUTOR ? "Distributor" : "Retailer");
        model.addAttribute("registrationPath", "/register/" + role.name().toLowerCase());
        return "auth/register-business";
    }

    private String registerBusiness(RegisterRequest request, BindingResult bindingResult, Model model, Role role) {
        request.setRole(role.name());
        model.addAttribute("accountType", role == Role.DISTRIBUTOR ? "Distributor" : "Retailer");
        model.addAttribute("registrationPath", "/register/" + role.name().toLowerCase());

        if (bindingResult.hasErrors()) {
            return "auth/register-business";
        }
        if (!request.passwordsMatch()) {
            model.addAttribute("errorMessage", "Password and confirm password do not match");
            return "auth/register-business";
        }
        try {
            authService.register(request);
        } catch (IllegalArgumentException | DuplicateResourceException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register-business";
        }
        return "redirect:/login?pendingApproval=true";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "auth/login";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam String email, Model model) {
        authService.initiatePasswordReset(email);
        model.addAttribute("message", "If an account exists for that email, a reset link has been generated.");
        return "auth/forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token, @RequestParam String newPassword, Model model) {
        try {
            authService.resetPassword(token, newPassword);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("token", token);
            return "auth/reset-password";
        }
        return "redirect:/login?resetSuccess=true";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("user", user);
        return "auth/profile";
    }

    @GetMapping("/profile/change-password")
    public String showChangePasswordForm(Model model) {
        model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        return "auth/change-password";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@Valid @ModelAttribute ChangePasswordRequest request,
                                  BindingResult bindingResult, Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/change-password";
        }
        try {
            authService.changePassword(authentication.getName(), request);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/change-password";
        }
        return "redirect:/profile?passwordChanged=true";
    }
}
