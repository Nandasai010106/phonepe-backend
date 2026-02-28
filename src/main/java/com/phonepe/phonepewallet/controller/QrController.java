package com.phonepe.phonepewallet.controller;

import com.phonepe.phonepewallet.dto.ApiResponse;
import com.phonepe.phonepewallet.dto.QrCodeResponse;
import com.phonepe.phonepewallet.service.QrCodeService;
import com.phonepe.phonepewallet.util.AuthTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/qr")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "QR Codes", description = "Generate QR codes for receiving money")
public class QrController {

    private final QrCodeService qrCodeService;

    @Operation(summary = "Generate QR code for current user")
    @GetMapping("/generate")
    public ResponseEntity<ApiResponse> generateQr(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "amount", required = false) BigDecimal amount) {
        try {
            String upiId = AuthTokenUtil.extractUpiId(authorization);
            if (amount != null && amount.signum() <= 0) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "Amount must be greater than 0"));
            }
            QrCodeResponse response = qrCodeService.generate(upiId, amount);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CACHE_CONTROL, "no-store, no-cache, must-revalidate, max-age=0")
                    .header(HttpHeaders.PRAGMA, "no-cache")
                    .header(HttpHeaders.EXPIRES, "0")
                    .body(new ApiResponse(true, "QR code generated", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
