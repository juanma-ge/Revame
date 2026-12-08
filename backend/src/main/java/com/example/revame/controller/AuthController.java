package com.example.revame.controller;

import com.example.revame.dto.auth.RegisterRequest;
import com.example.revame.dto.auth.LoginRequest;
import com.example.revame.dto.auth.AuthResponse;
import com.example.revame.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authServicio;

    public AuthController(AuthService authServicio) {
        this.authServicio = authServicio;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registrar(
            @Valid @RequestBody RegisterRequest peticion) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authServicio.registrar(peticion));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest peticion) {

        return ResponseEntity.ok(authServicio.login(peticion));
    }
}
