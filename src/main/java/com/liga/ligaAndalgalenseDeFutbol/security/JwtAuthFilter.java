package com.liga.ligaAndalgalenseDeFutbol.security;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.liga.ligaAndalgalenseDeFutbol.auth.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final TokenService tokenService;

    public JwtAuthFilter(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String auth = req.getHeader("Authorization");
        if (auth == null || auth.isBlank() || !auth.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        String token = auth.substring(7);
        try {
            DecodedJWT jwt = tokenService.verify(token); // valida firma/exp
            String username = jwt.getSubject();

            // ---- roles robustos: roles | authorities | scope(s) ----
            List<String> roles = jwt.getClaim("roles").asList(String.class);
            if (roles == null || roles.isEmpty()) {
                roles = jwt.getClaim("authorities").asList(String.class);
            }
            if (roles == null || roles.isEmpty()) {
                String scope = jwt.getClaim("scope").asString();
                if (scope == null || scope.isBlank()) scope = jwt.getClaim("scopes").asString();
                if (scope != null && !scope.isBlank()) {
                    roles = Arrays.stream(scope.split("[\\s,]+"))
                            .filter(s -> s != null && !s.isBlank())
                            .collect(Collectors.toList());
                }
            }
            if (roles == null) roles = List.of();

            // Mapear a ROLE_* (requerido por hasRole("ADMIN"))
            var authorities = roles.stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                    .distinct()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

            if (username != null) {
                var authToken = new UsernamePasswordAuthenticationToken(username, null, authorities);
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                SecurityContextHolder.getContext().setAuthentication(authToken);

                // 🔎 LOG: ver qué queda en el SecurityContext para este request
                if ("POST".equalsIgnoreCase(req.getMethod())
                        && req.getRequestURI().endsWith("/api/results")) {
                    log.info("JWT OK user={} rolesClaim={} authorities={}",
                            username, roles, authorities);
                }
            }
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(req, res);
    }
}
