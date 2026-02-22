package com.petadoption.frontend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        String uri = request.getRequestURI();

        // Skip auth for public paths
        if (uri.startsWith("/auth/") || uri.startsWith("/css/") ||
                uri.startsWith("/js/") || uri.startsWith("/images/") ||
                uri.equals("/error")) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("JWT_TOKEN") == null) {
            response.sendRedirect("/auth/login?sessionExpired");
            return false;
        }
        return true;
    }
}