package com.liga.ligaAndalgalenseDeFutbol.auth.response;

public record AuthResponse(String accessToken,
                           long   accessExpiresAtEpochMillis,
                           String refreshToken) {
}
