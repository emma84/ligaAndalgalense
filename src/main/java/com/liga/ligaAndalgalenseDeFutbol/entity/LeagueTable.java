package com.liga.ligaAndalgalenseDeFutbol.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tabla")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LeagueTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "competition_id", nullable = false)
    private Integer competitionId;

    @Column(name = "equipo_id", nullable = false)
    private Integer teamId;

    @Column(name = "puntos", nullable = false)
    private Integer points;

    @Column(name = "goles_favor", nullable = false)
    private Integer favorGoals;

    @Column(name = "goles_contra", nullable = false)
    private Integer againstGoals;

    @Column(name = "diferencia", nullable = false)
    private Integer difference;

    @Column(name = "partidos_jugados", nullable = false)
    private Integer matchesPlayed;

    @Column(name = "partidos_ganados", nullable = false)
    private Integer matchesWon;

    @Column(name = "partidos_empatados", nullable = false)
    private Integer matchesTied;

    @Column(name = "partidos_perdidos", nullable = false)
    private Integer matchesLost;

}
