package com.liga.ligaAndalgalenseDeFutbol.auth.response;

public record LoginResponse(String token, long expiresAtEpochMillis) {
}
