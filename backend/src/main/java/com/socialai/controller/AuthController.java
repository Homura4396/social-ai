package com.socialai.controller;

import com.socialai.dto.AuthDto;
import com.socialai.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /signup
     * Body: { "username": "alice", "password": "123456" }
     * Returns: 200 OK (empty body) on success
     */
    @PostMapping("/signup")
    public ResponseEntity<Void> signup(@Valid @RequestBody AuthDto.SignupRequest request) {
        authService.signup(request);
        return ResponseEntity.ok().build();
    }

    /**
     * POST /signin
     * Body: { "username": "alice", "password": "123456" }
     * Returns: JWT token string (plain text) — matches frontend: handleLoggedIn(data)
     */
    @PostMapping("/signin")
    public ResponseEntity<String> signin(@Valid @RequestBody AuthDto.SigninRequest request) {
        String token = authService.signin(request);
        return ResponseEntity.ok(token);
    }
}
