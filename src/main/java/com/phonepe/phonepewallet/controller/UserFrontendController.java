package com.phonepe.phonepewallet.controller;

import com.phonepe.phonepewallet.dto.ApiResponse;
import com.phonepe.phonepewallet.dto.UserProfileResponse;
import com.phonepe.phonepewallet.dto.WalletResponse;
import com.phonepe.phonepewallet.entity.User;
import com.phonepe.phonepewallet.service.UserService;
import com.phonepe.phonepewallet.service.WalletService;
import com.phonepe.phonepewallet.util.AuthTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "User (Frontend)", description = "Frontend-friendly user endpoints")
public class UserFrontendController {

    private final UserService userService;
    private final WalletService walletService;

    @Operation(summary = "Get user profile (frontend)")
    @GetMapping("/profile/{upiId}")
    public ResponseEntity<ApiResponse> getUserProfile(@PathVariable String upiId) {
        try {
            User user = userService.getUserProfile(upiId);
            return ResponseEntity.ok(new ApiResponse(true, "User profile retrieved", UserProfileResponse.from(user)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @Operation(summary = "Get wallet balance for current user (frontend)")
    @GetMapping("/balance")
    public ResponseEntity<ApiResponse> getWalletBalance(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        try {
            String upiId = AuthTokenUtil.extractUpiId(authorization);
            WalletResponse wallet = walletService.getWalletBalance(upiId);
            return ResponseEntity.ok(new ApiResponse(true, "Wallet balance retrieved", wallet));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
