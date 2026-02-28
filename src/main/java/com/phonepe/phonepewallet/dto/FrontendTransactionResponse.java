package com.phonepe.phonepewallet.dto;

import com.phonepe.phonepewallet.entity.Transaction.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FrontendTransactionResponse {
    private Long id;
    private String senderUpi;
    private String receiverUpi;
    private BigDecimal amount;
    private LocalDateTime timestamp;
    private String status;

    public static FrontendTransactionResponse from(TransactionResponse response) {
        if (response == null) {
            return null;
        }
        return new FrontendTransactionResponse(
                response.getTransactionId(),
                response.getSenderUpi(),
                response.getReceiverUpi(),
                response.getAmount(),
                response.getDate(),
                mapStatus(response.getStatus())
        );
    }

    private static String mapStatus(TransactionStatus status) {
        if (status == null) {
            return "unknown";
        }
        return switch (status) {
            case SUCCESS -> "completed";
            case FAILED -> "failed";
            case PENDING -> "pending";
        };
    }
}
