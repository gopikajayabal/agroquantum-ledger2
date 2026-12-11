package com.agroquantumledger.controller;

import com.agroquantumledger.entity.Role;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.exception.ResourceNotFoundException;
import com.agroquantumledger.repository.UserRepository;
import com.agroquantumledger.service.AuditService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    /** Only distributor and retailer registrations require admin approval. */
    private static final List<Role> STAFF_ROLES = List.of(Role.DISTRIBUTOR, Role.RETAILER);

    private final UserRepository userRepository;
    private final AuditService auditService;

    public AdminController(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(required = false) Role role, Model model) {
        model.addAttribute("users", role != null ? userRepository.findByRole(role) : userRepository.findAll());
        model.addAttribute("roles", Role.values());
        model.addAttribute("selectedRole", role);
        return "admin/users";
    }

    @GetMapping("/users/pending")
    public String pendingApprovals(Model model) {
        model.addAttribute("users", userRepository.findByRoleInAndApprovedFalse(STAFF_ROLES));
        return "admin/pending-approvals";
    }

    @PostMapping("/users/{id}/approve")
    public String approveUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!STAFF_ROLES.contains(user.getRole()) || user.isApproved()) {
            throw new IllegalArgumentException("Only pending distributor or retailer accounts can be approved");
        }
        user.setApproved(true);
        userRepository.save(user);
        auditService.log("admin", "USER_APPROVED", "User", user.getUuid(), "Approved by admin");
        return "redirect:/admin/users/pending";
    }

    @PostMapping("/users/{id}/disable")
    public String disableUser(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(u -> {
            u.setEnabled(false);
            userRepository.save(u);
            auditService.log("admin", "USER_DISABLED", "User", u.getUuid(), "Disabled by admin");
        });
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/enable")
    public String enableUser(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(u -> {
            u.setEnabled(true);
            userRepository.save(u);
            auditService.log("admin", "USER_ENABLED", "User", u.getUuid(), "Enabled by admin");
        });
        return "redirect:/admin/users";
    }

    @GetMapping("/audit-logs")
    public String auditLogs(Model model) {
        model.addAttribute("logs", auditService.recent());
        return "admin/audit-logs";
    }
}
