package com.stratify4.stratify4.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String auth = authority.getAuthority().toUpperCase();
            if (auth.contains("ADMIN")) {
                response.sendRedirect(request.getContextPath() + "/admin");
                return;
            } else if (auth.contains("PROVEEDOR")) {
                response.sendRedirect(request.getContextPath() + "/proveedor");
                return;
            }
        }
        response.sendRedirect(request.getContextPath() + "/usuario");
    }
}
