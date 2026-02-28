package com.phonepe.phonepewallet.util;

public final class AuthTokenUtil {
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String TOKEN_PREFIX = "upi:";

    private AuthTokenUtil() {
    }

    public static String buildToken(String upiId) {
        if (upiId == null || upiId.isBlank()) {
            throw new IllegalArgumentException("UPI ID is required to build token");
        }
        return TOKEN_PREFIX + upiId;
    }

    public static String extractUpiId(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new IllegalArgumentException("Missing Authorization header");
        }

        String token = authorizationHeader.trim();
        if (token.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            token = token.substring(BEARER_PREFIX.length()).trim();
        }

        if (token.startsWith(TOKEN_PREFIX)) {
            token = token.substring(TOKEN_PREFIX.length());
        }

        if (token.isBlank()) {
            throw new IllegalArgumentException("Invalid Authorization token");
        }

        return token;
    }
}
