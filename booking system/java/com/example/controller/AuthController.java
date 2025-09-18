package com.example.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.DTO.AuthRequest;
import com.example.DTO.AuthResponse;
import com.example.config.JwtUtil;
import com.example.entity.User;
import com.example.repository.UserRepository;
import com.example.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {

    	Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.userName(), req.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        var roles = userDetails.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toList());

        String token = jwtUtil.generateToken(userDetails.getUsername(), roles);

        return ResponseEntity.ok(new AuthResponse(token, "Bearer"));
    }
    
    @PostMapping("/signup")
    public String signup(@RequestBody User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "User registered successfully!";
    }
}


