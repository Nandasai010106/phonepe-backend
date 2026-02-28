package com.phonepe.phonepewallet.controller;
import com.phonepe.phonepewallet.dto.AddMoneyFrontendRequest;
import com.phonepe.phonepewallet.dto.AddMoneyFrontendResponse;
import com.phonepe.phonepewallet.dto.AddMoneyRequest;
import com.phonepe.phonepewallet.dto.ApiResponse;
import com.phonepe.phonepewallet.dto.FrontendTransactionResponse;
import com.phonepe.phonepewallet.dto.WalletResponse;
import com.phonepe.phonepewallet.service.TransactionService;
import com.phonepe.phonepewallet.service.WalletService;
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
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Wallet Management", description = "APIs for wallet balance management and adding money")
public class WalletController {

    private final WalletService walletService;
    private final TransactionService transactionService;

    @Operation(summary = "Get wallet balance",
            description = "Retrieve wallet balance for a given UPI ID")
    @GetMapping("/{upiId}")
    public ResponseEntity<ApiResponse> getWalletBalance(@PathVariable String upiId) {
        try {
            WalletResponse wallet = walletService.getWalletBalance(upiId);
            return ResponseEntity.ok(new ApiResponse(true, "Wallet balance retrieved", wallet));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @Operation(summary = "Add money to wallet",
            description = "Add money to wallet using UPI ID (dummy operation for demo)")
    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addMoney(@Valid @RequestBody AddMoneyRequest request) {
        try {
            WalletResponse wallet = walletService.addMoney(request);
            return ResponseEntity.ok(new ApiResponse(true, "Money added successfully", wallet));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @Operation(summary = "Add money to wallet (frontend)",
            description = "Add money for the current user derived from Authorization token")
    @PostMapping("/add-money")
    public ResponseEntity<ApiResponse> addMoneyForCurrentUser(
            @Valid @RequestBody AddMoneyFrontendRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        try {
            String upiId = AuthTokenUtil.extractUpiId(authorization);
            WalletResponse wallet = walletService.addMoney(new AddMoneyRequest(upiId, request.getAmount()));
            AddMoneyFrontendResponse response = new AddMoneyFrontendResponse(
                    wallet.getBalance(),
                    wallet.getBalance(),
                    wallet.getUpiId(),
                    wallet.getWalletId()
            );
            return ResponseEntity.ok(new ApiResponse(true, "Money added successfully", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @Operation(summary = "Get wallet transactions (frontend)")
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse> getWalletTransactions(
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

            return ResponseEntity.ok(new ApiResponse(true, "Transactions retrieved",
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
