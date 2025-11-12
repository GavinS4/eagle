package com.eaglebank.api;

import com.eaglebank.api.dto.CommonDtos.*;
import com.eaglebank.domain.User;
import com.eaglebank.repo.UserRepo;
import com.eaglebank.security.JwtService;
import com.eaglebank.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {

    private final UserRepo userRepo;
    private final JwtService jwtService;
    private final com.eaglebank.service.AuthService authService;

    public AuthController(UserRepo userRepo, JwtService jwtService, com.eaglebank.service.AuthService authService) {
        this.userRepo = userRepo;
        this.jwtService = jwtService;
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req){
        User u = userRepo.findByEmail(req.email).orElseThrow(() -> new UserService.NotFoundException("Invalid credentials"));
        if (!authService.verifyPassword(u, req.password)) throw new UserService.NotFoundException("Invalid credentials");
        String token = jwtService.generateToken(u.getId(), Map.of("email", u.getEmail()));
        return ResponseEntity.ok(new TokenResponse(token));
    }
}
