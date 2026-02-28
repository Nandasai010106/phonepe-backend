package com.phonepe.phonepewallet.controller;

import com.phonepe.phonepewallet.dto.ApiResponse;
import com.phonepe.phonepewallet.dto.AuthResponse;
import com.phonepe.phonepewallet.dto.LoginRequest;
import com.phonepe.phonepewallet.dto.UserProfileResponse;
import com.phonepe.phonepewallet.dto.UserRegistrationRequest;
import com.phonepe.phonepewallet.entity.User;
import com.phonepe.phonepewallet.service.UserService;
import com.phonepe.phonepewallet.util.AuthTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Auth", description = "Frontend-friendly authentication endpoints")
public class AuthController {

    private final UserService userService;

    @Operation(summary = "Register new user (frontend)")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        try {
            User user = userService.registerUser(request);
            String token = AuthTokenUtil.buildToken(user.getUpiId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AuthResponse(true, "User registered successfully", token, UserProfileResponse.from(user)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse(false, e.getMessage(), null, null));
        }
    }

    @Operation(summary = "Login user (frontend)")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            User user = userService.login(request);
            String token = AuthTokenUtil.buildToken(user.getUpiId());
            return ResponseEntity.ok(new AuthResponse(true, "Login successful", token, UserProfileResponse.from(user)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse(false, e.getMessage(), null, null));
        }
    }

    @Operation(summary = "Get current user (frontend)")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        try {
            String upiId = AuthTokenUtil.extractUpiId(authorization);
            User user = userService.getUserProfile(upiId);
            return ResponseEntity.ok(new ApiResponse(true, "User retrieved", UserProfileResponse.from(user)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
