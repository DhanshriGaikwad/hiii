package com.example.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.service.CustomUserDetailsService;

import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService; 

    public JwtAuthenticationFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        String token = null;
        
        if (header != null) {
            System.out.println("=== JwtAuthenticationFilter Triggered ===");
            System.out.println("Header: " + header);
        }
        
        if (header != null && header.startsWith("Bearer ")) {
            token = header.substring(7);
            System.out.println("Extracted Token: " + token);
        }

        if (token != null) {
            System.out.println("Token valid? " + jwtUtil.validateToken(token));
        }

        System.out.println("Existing Auth before: " + SecurityContextHolder.getContext().getAuthentication());

        
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            token = header.substring(7);
        }

        if (token != null && jwtUtil.validateToken(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            String username = jwtUtil.getUsernameFromToken(token);
            var userDetails = userDetailsService.loadUserByUsername(username);

            List<SimpleGrantedAuthority> authorities = jwtUtil.getRolesFromToken(token).stream()
            		.map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

            var auth = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
            
            var contextAuth = SecurityContextHolder.getContext().getAuthentication();
            if (contextAuth != null) {
                System.out.println(">> Authenticated as: " + contextAuth.getName());
                System.out.println(">> Authorities: " + contextAuth.getAuthorities());
            }
        }

        filterChain.doFilter(request, response);
    }
}
