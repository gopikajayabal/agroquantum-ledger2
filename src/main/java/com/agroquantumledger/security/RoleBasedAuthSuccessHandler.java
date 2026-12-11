package com.agroquantumledger.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

import java.io.IOException;
import java.util.Optional;

/** After a successful login, redirects each role to its own dashboard. */
public class RoleBasedAuthSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                         Authentication authentication) throws IOException, ServletException {

        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_CUSTOMER");

        String target = switch (role) {
            case "ROLE_ADMIN" -> "/admin/dashboard";
            case "ROLE_FARMER" -> "/farmer/dashboard";
            case "ROLE_DISTRIBUTOR" -> "/distributor/dashboard";
            case "ROLE_RETAILER" -> "/retailer/dashboard";
            default -> "/customer/dashboard";
        };

        getRedirectStrategy().sendRedirect(request, response, target);
    }
}
