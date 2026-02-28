package com.phonepe.phonepewallet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrCodeResponse {
    private String upiId;
    private String qrId;
    private String key;
    private String payload;
    private String issuedAt;
    private String dataUrl;
}
