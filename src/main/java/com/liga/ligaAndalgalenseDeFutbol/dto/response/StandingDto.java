package com.liga.ligaAndalgalenseDeFutbol.dto.response;

public record StandingDto(
        int position,
        int teamId,
        String teamName,
        int points,
        int pj,
        int pg,
        int pe,
        int pp,
        int gf,
        int gc,
        int dg
) {}

