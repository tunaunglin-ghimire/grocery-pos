package com.arzuro.pos.auth.controller;

import com.arzuro.pos.auth.dto.LoginRequest;
import com.arzuro.pos.auth.dto.LoginResponse;
import com.arzuro.pos.auth.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(
            AuthService authService
    ){
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request
    ){
        return ResponseEntity.ok(
                authService.login(request)
        );
    }
}
