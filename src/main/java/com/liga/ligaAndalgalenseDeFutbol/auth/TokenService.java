package com.liga.ligaAndalgalenseDeFutbol.auth;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TokenService {

    private final Algorithm algorithm;
    private final long expMillis;

    public TokenService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.exp-min}") long expMin
    ) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.expMillis = expMin * 60_000;
    }

    public String generate(String username, List<String> roles) {
        long now = System.currentTimeMillis();
        return JWT.create()
                .withSubject(username)
                .withClaim("roles", roles)
                .withIssuedAt(new Date(now))
                .withExpiresAt(new Date(now + expMillis))
                .sign(algorithm);
    }

    public DecodedJWT verify(String token) {
        return JWT.require(algorithm).build().verify(token);
    }
}
