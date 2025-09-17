package com.liga.ligaAndalgalenseDeFutbol.auth.repo;

import com.liga.ligaAndalgalenseDeFutbol.auth.model.RefreshToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @EntityGraph(attributePaths = {"user", "user.roles"})
    Optional<RefreshToken> findByToken(String token);
}
