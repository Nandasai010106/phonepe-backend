package com.phonepe.phonepewallet.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.phonepe.phonepewallet.dto.QrCodeResponse;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class QrCodeService {
    private static final int QR_SIZE = 320;

    public QrCodeResponse generate(String upiId, BigDecimal amount) {
        String qrId = UUID.randomUUID().toString();
        String key = qrId.replace("-", "");
        Instant issuedAt = Instant.now();
        String payload = buildPayload(upiId, amount, qrId, key, issuedAt);
        String dataUrl = encodeQrDataUrl(payload);

        return new QrCodeResponse(
                upiId,
                qrId,
                key,
                payload,
                issuedAt.toString(),
                dataUrl
        );
    }

    private String buildPayload(String upiId, BigDecimal amount, String qrId, String key, Instant issuedAt) {
        StringBuilder payload = new StringBuilder("phonepe://pay?upi=");
        payload.append(urlEncode(upiId));
        if (amount != null) {
            payload.append("&amount=")
                    .append(urlEncode(amount.stripTrailingZeros().toPlainString()));
        }
        payload.append("&key=").append(urlEncode(key));
        payload.append("&qrId=").append(urlEncode(qrId));
        payload.append("&ts=").append(issuedAt.toEpochMilli());
        return payload.toString();
    }

    private String encodeQrDataUrl(String payload) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(payload, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE);
            BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "png", outputStream);
            String base64 = Base64.getEncoder().encodeToString(outputStream.toByteArray());
            return "data:image/png;base64," + base64;
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Unable to generate QR code", e);
        }
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
