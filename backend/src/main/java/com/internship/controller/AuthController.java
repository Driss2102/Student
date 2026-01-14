package com.internship.controller;

import com.internship.dto.AuthResponse;
import com.internship.dto.LoginRequest;
import com.internship.dto.RegisterRequest;
import com.internship.entity.Role;
import com.internship.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user (Students only for self-registration)")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request)
            throws ExecutionException, InterruptedException {

        // Public registration is only for students
        if (request.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().build();
        }

        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request)
            throws ExecutionException, InterruptedException {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
