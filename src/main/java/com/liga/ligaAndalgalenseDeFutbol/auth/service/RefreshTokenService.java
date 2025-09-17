package com.liga.ligaAndalgalenseDeFutbol.auth.service;

import com.liga.ligaAndalgalenseDeFutbol.auth.model.AppUser;
import com.liga.ligaAndalgalenseDeFutbol.auth.model.RefreshToken;
import com.liga.ligaAndalgalenseDeFutbol.auth.repo.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repo;
    private final long expDays;

    public RefreshTokenService(RefreshTokenRepository repo,
                               @Value("${app.jwt.refresh-exp-days}") long expDays) {
        this.repo = repo;
        this.expDays = expDays;
    }

    public RefreshToken createFor(AppUser user) {
        var rt = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(Instant.now().plus(expDays, ChronoUnit.DAYS))
                .revoked(false)
                .build();
        return repo.save(rt);
    }

    public RefreshToken validateUsable(String token) {
        var rt = repo.findByToken(token).orElseThrow(() ->
                new IllegalArgumentException("refresh token inválido"));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalStateException("refresh token expirado o revocado");
        }
        return rt;
    }

    public RefreshToken rotate(RefreshToken old) {
        // revoke old
        old.setRevoked(true);
        repo.save(old);
        // new one for same user
        return createFor(old.getUser());
    }

    public void revoke(String token) {
        repo.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            repo.save(rt);
        });
    }
}
