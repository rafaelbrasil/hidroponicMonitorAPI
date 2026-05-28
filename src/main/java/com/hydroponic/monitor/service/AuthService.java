package com.hydroponic.monitor.service;
import com.hydroponic.monitor.dto.LoginRequest;
import com.hydroponic.monitor.dto.LoginResponse;
import com.hydroponic.monitor.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    public LoginResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        String token = jwtUtil.generateToken(userDetails.getUsername());
        return LoginResponse.builder()
            .token(token)
            .username(userDetails.getUsername())
            .role(userDetails.getAuthorities().iterator().next().getAuthority())
            .expiresIn(jwtUtil.getExpirationMs())
            .build();
    }
}
