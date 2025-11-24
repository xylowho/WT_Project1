package com.skillswap.util;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
        
        // Allow access to login page, registration page, and static resources
        if (isPublicResource(path)) {
            chain.doFilter(request, response);
            return;
        }
        
        // Check if user is authenticated
        if (SessionUtil.isUserLoggedIn(httpRequest)) {
            // If the path is admin-only, ensure user has admin role
            if (path.startsWith("/admin") || path.startsWith("/api/admin")) {
                if (SessionUtil.isUserInRole(httpRequest, "admin")) {
                    chain.doFilter(request, response);
                } else {
                    // Not authorized for admin paths
                    httpResponse.sendRedirect(httpRequest.getContextPath() + "/dashboard.jsp");
                }
            } else {
                chain.doFilter(request, response);
            }
        } else {
            // User is not logged in, redirect to login page
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.jsp");
        }
    }

    private boolean isPublicResource(String path) {
        return path.equals("/login.jsp") ||
               path.equals("/register.jsp") ||
               path.startsWith("/resources/") ||
               path.endsWith(".css") ||
               path.endsWith(".js") ||
               path.endsWith(".ico") ||
               path.startsWith("/api/auth/"); // Allow access to authentication endpoints
    }

    @Override
    public void destroy() {
    }
}