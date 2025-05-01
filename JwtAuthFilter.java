package com.article.hub.filter;

import com.article.hub.jwtService.JwtService;
import com.article.hub.jwtService.UserInfoService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    // List of endpoints excluded from JWT validation
    private final List<String> allowedEndpoints = Arrays.asList(
            "/appuser/addNewAppuser",
            "/appuser/login",
            "/article/getAllPublishedArticle"
    );

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserInfoService userDetailsService;

    private String email; // Class-level variable to store email

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        String authHeader = request.getHeader("Authorization");

        // Skip JWT validation for allowed endpoints
        if (allowedEndpoints.contains(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Validate JWT token if Authorization header is present
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // Extract token after "Bearer "
            if (token.isEmpty()) {
                log.warn("Empty JWT token for request: {}", requestURI);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("Empty JWT token.");
                return;
            }

            try {
                email = jwtService.extractUsername(token); // Extract email from JWT

                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                    // Validate the token against user details
                    if (jwtService.validateToken(token, userDetails)) {
                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    } else {
                        log.warn("Invalid JWT token for email: {}", email);
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.getWriter().write("Invalid JWT token.");
                        return;
                    }
                }
            } catch (Exception e) {
                log.error("Authentication error for request {}: {}", requestURI, e.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid or expired JWT token.");
                return;
            }
        } else {
            log.warn("Missing or invalid Authorization header for request: {}", requestURI);
        }

        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }

    // Public method to retrieve the stored email
    public String getEmail() {
        return email;
    }
}
