package com.example.hallmgmt.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        // Skip JWT processing for public endpoints
        String requestPath = request.getRequestURI();
        String method = request.getMethod();
        
        log.debug("🔍 JWT Filter - Processing: {} {}", method, requestPath);
        
        if (isPublicEndpoint(requestPath, method)) {
            log.info("✅ JWT Filter - Allowing public endpoint: {} {}", method, requestPath);
            filterChain.doFilter(request, response);
            return;
        }
        
        log.debug("🔒 JWT Filter - Processing protected endpoint: {} {}", method, requestPath);
        
        final String authorizationHeader = request.getHeader("Authorization");
        
        String username = null;
        String jwt = null;
        
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            try {
                username = jwtUtil.extractUsername(jwt);
                log.debug("✅ JWT Filter - Extracted username: {}", username);
            } catch (Exception e) {
                log.warn("❌ JWT Filter - JWT token is invalid or expired: {}", e.getMessage());
            }
        } else {
            log.debug("⚠️ JWT Filter - No Authorization header or not Bearer token for protected endpoint");
        }
        
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                log.debug("✅ JWT Filter - Loaded user: {}", userDetails.getUsername());
                log.debug("✅ JWT Filter - User authorities: {}", userDetails.getAuthorities());
                
                if (jwtUtil.validateToken(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = 
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("✅ JWT Filter - Authentication set successfully");
                } else {
                    log.warn("❌ JWT Filter - Token validation failed");
                }
            } catch (Exception e) {
                log.error("❌ JWT Filter - Error setting authentication: {}", e.getMessage(), e);
            }
        }
        
        filterChain.doFilter(request, response);
    }
    
    private boolean isPublicEndpoint(String requestPath, String method) {
        // Define public endpoints that should skip JWT processing entirely
        return requestPath.startsWith("/api/auth/") || 
               requestPath.startsWith("/api/public/") ||  // All public API endpoints
               requestPath.startsWith("/frontend/") ||
               requestPath.startsWith("/swagger-ui/") ||
               requestPath.startsWith("/v3/api-docs/") ||
               requestPath.startsWith("/api-docs/") ||
               requestPath.equals("/actuator/health") ||
               "OPTIONS".equalsIgnoreCase(method) || // CORS preflight requests
               (requestPath.equals("/api/admin/test-auth") && "GET".equalsIgnoreCase(method));
    }
} 
