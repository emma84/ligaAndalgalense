package com.liga.ligaAndalgalenseDeFutbol.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "partidos")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // En tu DB 'fecha' es el número de jornada (INT)
    @Column(name = "fecha", nullable = false)
    private Integer date;

    @Column(name = "competition_id", nullable = false)
    private Integer competitionId;

    // Por ahora manejamos FKs como IDs (simple)
    @Column(name = "equipo_local")
    private Integer localTeam;

    @Column(name = "equipo_visitante")
    private Integer visitTeam;

    @Column(name = "goles_local")
    private Integer localGoals;

    @Column(name = "goles_visitante")
    private Integer visitGoals;

}
