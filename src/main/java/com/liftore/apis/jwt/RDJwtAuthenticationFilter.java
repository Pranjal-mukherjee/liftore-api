package com.liftore.apis.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftore.apis.dashboard.publisheruser.serviceimpl.RDPartnerDetailsService;
import com.liftore.apis.dashboard.sellerUser.serviceimpl.RDSellerDetailsService;
import com.liftore.apis.exception.RDExceptionResponse;
import com.liftore.apis.exception.RDUnAuthorizedException;
import com.liftore.apis.serviceimpl.RDAdminDetailsService;
import com.liftore.apis.serviceimpl.RDUserDetailsService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Configuration
public class RDJwtAuthenticationFilter extends OncePerRequestFilter {
    private final RDJwtService jwtService;
    private final RDUserDetailsService userDetailsService;
    private final RDAdminDetailsService adminDetailsService;
    private final RDSellerDetailsService sellerDetailsService;
    private final RDPartnerDetailsService partnerDetailsService;
    private final RequestMatcher requestMatcher;

    public RDJwtAuthenticationFilter(RDJwtService jwtService, RDUserDetailsService userDetailsService, RDAdminDetailsService adminDetailsService, RDSellerDetailsService sellerDetailsService, RDPartnerDetailsService partnerDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.adminDetailsService = adminDetailsService;
        this.sellerDetailsService = sellerDetailsService;
        this.partnerDetailsService = partnerDetailsService;
        this.requestMatcher = new OrRequestMatcher(
                new AntPathRequestMatcher("/api/v1/secure/**"),
                new AntPathRequestMatcher("/api/v1/admin/**"),
                new AntPathRequestMatcher("/api/v1/auth/secure/**"),
                new AntPathRequestMatcher("/api/v1/dashboard/**")
        );
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (!requestMatcher.matches(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        String authHeader = request.getHeader("Authorization");
        String jwt;
        String username = null;
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            customExceptionHandler(response, HttpStatus.UNAUTHORIZED, "Unauthorized");
            return;
        }
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            jwt = authHeader.substring(7);
            if(jwtService.isTokenExpired(jwt)){
                customExceptionHandler(response, HttpStatus.UNAUTHORIZED, "Unauthorized");
                return;
            }
            Claims claims = null;
            try {
                claims = jwtService.extractAllClaims(jwt);
                username = claims.getSubject();
            } catch (Exception e) {
                customExceptionHandler(response, HttpStatus.UNAUTHORIZED, "Unauthorized");
                return;
            }

            if (username != null) {
                UserDetails userDetails = null;
                Object role = claims.get("role");
                Object partner = claims.get("partner");
                if ("ROLE_USER".equals(role)) {
                    userDetails = this.userDetailsService.loadUserByUsername(username, partner);
                } else if ("ROLE_ADMIN".equals(role)) {
                    userDetails = this.adminDetailsService.loadUserByUsername(username);
                } else if ("ROLE_SELLER_USER".equals(role)) {
                    userDetails = this.sellerDetailsService.loadUserByUsername(username);
                }
                else if("ROLE_PARTNER_USER".equals(role)){
                    userDetails = this.partnerDetailsService.loadUserByUsername(username);
                }

                if (userDetails == null) {
                    customExceptionHandler(response, HttpStatus.UNAUTHORIZED, "Unauthorized");
                    return;
                }
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                } else {
                    throw new RDUnAuthorizedException("Unauthorized");
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private static void customExceptionHandler(HttpServletResponse response, HttpStatus httpStatus, String message) throws IOException {
        RDExceptionResponse exceptionResponse = new RDExceptionResponse(httpStatus.value(), message);
        ObjectMapper mapper = new ObjectMapper();
        String jsonResponse = mapper.writeValueAsString(exceptionResponse);
        response.setStatus(httpStatus.value());
        response.setContentType("application/json");
        response.getWriter().write(jsonResponse);
    }
}