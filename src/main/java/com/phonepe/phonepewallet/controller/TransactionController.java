package com.phonepe.phonepewallet.controller;
import com.phonepe.phonepewallet.dto.ApiResponse;
import com.phonepe.phonepewallet.dto.FrontendTransactionResponse;
import com.phonepe.phonepewallet.dto.SendMoneyRequest;
import com.phonepe.phonepewallet.dto.TransactionResponse;
import com.phonepe.phonepewallet.service.TransactionService;
import com.phonepe.phonepewallet.util.AuthTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transaction")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Transaction Operations", description = "Core APIs for sending money and viewing transaction history")
public class TransactionController {

    private final TransactionService transactionService;

    @Operation(summary = "Send money",
            description = "Send money from sender to receiver. Validates UPI IDs, checks balance, deducts from sender, adds to receiver, and saves transaction record.")
    @PostMapping("/send")
    public ResponseEntity<ApiResponse> sendMoney(
            @Valid @RequestBody SendMoneyRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        try {
            if (request.getSenderUpi() == null || request.getSenderUpi().isBlank()) {
                request.setSenderUpi(AuthTokenUtil.extractUpiId(authorization));
            }
            TransactionResponse transaction = transactionService.sendMoney(request);
            return ResponseEntity.ok(new ApiResponse(true, "Money sent successfully",
                    FrontendTransactionResponse.from(transaction)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @Operation(summary = "Get transaction history",
            description = "Retrieve all sent and received transactions for a given UPI ID")
    @GetMapping("/history/{upiId}")
    public ResponseEntity<ApiResponse> getTransactionHistory(@PathVariable String upiId) {
        try {
            List<TransactionResponse> transactions = transactionService.getTransactionHistory(upiId);
            return ResponseEntity.ok(new ApiResponse(true, "Transaction history retrieved", transactions));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @Operation(summary = "Get transaction history for current user (frontend)")
    @GetMapping("/history")
    public ResponseEntity<ApiResponse> getTransactionHistoryForCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "limit", required = false) Integer limit,
            @RequestParam(value = "offset", required = false) Integer offset) {
        try {
            String upiId = AuthTokenUtil.extractUpiId(authorization);
            List<FrontendTransactionResponse> transactions = transactionService.getTransactionHistory(upiId)
                    .stream()
                    .map(FrontendTransactionResponse::from)
                    .collect(Collectors.toList());

            int safeOffset = offset != null && offset > 0 ? offset : 0;
            int safeLimit = limit != null && limit > 0 ? limit : transactions.size();
            int fromIndex = Math.min(safeOffset, transactions.size());
            int toIndex = Math.min(fromIndex + safeLimit, transactions.size());

            return ResponseEntity.ok(new ApiResponse(true, "Transaction history retrieved",
                    transactions.subList(fromIndex, toIndex)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
