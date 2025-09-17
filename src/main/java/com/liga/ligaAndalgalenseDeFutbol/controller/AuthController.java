package com.liga.ligaAndalgalenseDeFutbol.controller;

import com.liga.ligaAndalgalenseDeFutbol.auth.*;
import com.liga.ligaAndalgalenseDeFutbol.auth.model.AppUser;
import com.liga.ligaAndalgalenseDeFutbol.auth.model.RefreshToken;
import com.liga.ligaAndalgalenseDeFutbol.auth.repo.UserRepository;
import com.liga.ligaAndalgalenseDeFutbol.auth.request.LoginRequest;
import com.liga.ligaAndalgalenseDeFutbol.auth.request.RefreshRequest;
import com.liga.ligaAndalgalenseDeFutbol.auth.response.AuthResponse;
import com.liga.ligaAndalgalenseDeFutbol.auth.service.RefreshTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final TokenService tokenService;
    private final RefreshTokenService refreshService;
    private final UserRepository users;

    public AuthController(AuthenticationManager authManager,
                          TokenService tokenService,
                          RefreshTokenService refreshService,
                          UserRepository users) {
        this.authManager = authManager;
        this.tokenService = tokenService;
        this.refreshService = refreshService;
        this.users = users;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password())
        );
        var roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(r -> r.startsWith("ROLE_") ? r.substring(5) : r)
                .toList();

        // usuario desde DB para asociar refresh
        AppUser user = users.findByUsername(req.username()).orElseThrow();
        RefreshToken rt = refreshService.createFor(user);

        String access = tokenService.generate(req.username(), roles);
        long   exp    = System.currentTimeMillis() + (1000L * 60L * 120L); // o devolvé lo real desde TokenService
        return ResponseEntity.ok(new AuthResponse(access, exp, rt.getToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest req) {
        var valid = refreshService.validateUsable(req.refreshToken());
        var user  = valid.getUser();
        var roles = user.getRoles().stream().map(r -> r.getName()).toList();

        // rotate refresh token
        var newRt = refreshService.rotate(valid);

        String access = tokenService.generate(user.getUsername(), roles);
        long   exp    = System.currentTimeMillis() + (1000L * 60L * 120L);
        return ResponseEntity.ok(new AuthResponse(access, exp, newRt.getToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody RefreshRequest req) {
        refreshService.revoke(req.refreshToken());
        return ResponseEntity.noContent().build();
    }
}