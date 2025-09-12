package com.liga.ligaAndalgalenseDeFutbol.repository.projection;

public interface StandingsRow {

    Integer getPosition();
    Integer getTeamId();
    String  getTeamName();
    Integer getPoints();
    Integer getPj();  // partidos_jugados
    Integer getPg();  // partidos_ganados
    Integer getPe();  // partidos_empatados
    Integer getPp();  // partidos_perdidos
    Integer getGf();  // goles_favor
    Integer getGc();  // goles_contra
    Integer getDg();  // diferencia
}
