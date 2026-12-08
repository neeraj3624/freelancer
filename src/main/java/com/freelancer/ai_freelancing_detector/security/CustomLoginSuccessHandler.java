package com.freelancer.ai_freelancing_detector.security;

import java.io.IOException;
import java.util.Collection;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.freelancer.ai_freelancing_detector.enums.Role;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
            )
            throws IOException, ServletException {
    	
    	System.out.println("Login successful for user: " + authentication.getName());

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        String contextPath = request.getContextPath();

        for (GrantedAuthority authority : authorities) {

            if (authority.getAuthority().equals("ROLE_"+Role.CLIENT)) {
                response.sendRedirect(contextPath+"/client/dashboard");
                return;
            }

            if (authority.getAuthority().equals("ROLE_"+Role.DEVELOPER)) {
                response.sendRedirect(contextPath+"/freelancer/dashboard");
                return;
            }
            
            if (authority.getAuthority().equals("ROLE_"+Role.ADMIN)) {
                response.sendRedirect(contextPath+"/admin/dashboard");
                return;
            }
        }

        response.sendRedirect("/");
    }
}