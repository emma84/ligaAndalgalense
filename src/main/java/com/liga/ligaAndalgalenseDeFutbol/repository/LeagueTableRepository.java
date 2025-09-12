package com.liga.ligaAndalgalenseDeFutbol.repository;

import com.liga.ligaAndalgalenseDeFutbol.entity.LeagueTable;
import com.liga.ligaAndalgalenseDeFutbol.repository.projection.StandingsRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeagueTableRepository extends JpaRepository<LeagueTable, Integer> {

    /* 1) wipe sólo de esa competición */
    @Modifying
    @Query(value = "DELETE FROM tabla WHERE competition_id = :compId", nativeQuery = true)
    void wipeTable(@Param("compId") int compId);

    /* 2) rebuild sólo de esa competición (INSERT … SELECT) */
    @Modifying
    @Query(value = """
        INSERT INTO tabla (
          competition_id, equipo_id, puntos, goles_favor, goles_contra, diferencia,
          partidos_jugados, partidos_ganados, partidos_empatados, partidos_perdidos
        )
        SELECT
          e.competition_id,
          e.id AS equipo_id,

          (COALESCE(SUM(CASE
              WHEN (p.equipo_local = e.id AND p.goles_local > p.goles_visitante)
                OR (p.equipo_visitante = e.id AND p.goles_visitante > p.goles_local)
            THEN 1 ELSE 0 END),0) * 3)
          + COALESCE(SUM(CASE
              WHEN p.goles_local IS NOT NULL AND p.goles_visitante IS NOT NULL
                   AND p.goles_local = p.goles_visitante
                   AND (p.equipo_local = e.id OR p.equipo_visitante = e.id)
            THEN 1 ELSE 0 END),0) AS puntos,

          COALESCE(SUM(CASE
              WHEN p.equipo_local = e.id THEN COALESCE(p.goles_local,0)
              WHEN p.equipo_visitante = e.id THEN COALESCE(p.goles_visitante,0)
              ELSE 0 END),0) AS goles_favor,

          COALESCE(SUM(CASE
              WHEN p.equipo_local = e.id THEN COALESCE(p.goles_visitante,0)
              WHEN p.equipo_visitante = e.id THEN COALESCE(p.goles_local,0)
              ELSE 0 END),0) AS goles_contra,

          (COALESCE(SUM(CASE
              WHEN p.equipo_local = e.id THEN COALESCE(p.goles_local,0)
              WHEN p.equipo_visitante = e.id THEN COALESCE(p.goles_visitante,0)
              ELSE 0 END),0)
           -
           COALESCE(SUM(CASE
              WHEN p.equipo_local = e.id THEN COALESCE(p.goles_visitante,0)
              WHEN p.equipo_visitante = e.id THEN COALESCE(p.goles_local,0)
              ELSE 0 END),0)) AS diferencia,

          COALESCE(SUM(CASE
              WHEN p.goles_local IS NOT NULL AND p.goles_visitante IS NOT NULL
                   AND (p.equipo_local = e.id OR p.equipo_visitante = e.id)
            THEN 1 ELSE 0 END),0) AS partidos_jugados,

          COALESCE(SUM(CASE
              WHEN p.goles_local IS NOT NULL AND p.goles_visitante IS NOT NULL
                   AND ((p.equipo_local = e.id AND p.goles_local > p.goles_visitante)
                     OR (p.equipo_visitante = e.id AND p.goles_visitante > p.goles_local))
            THEN 1 ELSE 0 END),0) AS partidos_ganados,

          COALESCE(SUM(CASE
              WHEN p.goles_local IS NOT NULL AND p.goles_visitante IS NOT NULL
                   AND p.goles_local = p.goles_visitante
                   AND (p.equipo_local = e.id OR p.equipo_visitante = e.id)
            THEN 1 ELSE 0 END),0) AS partidos_empatados,

          COALESCE(SUM(CASE
              WHEN p.goles_local IS NOT NULL AND p.goles_visitante IS NOT NULL
                   AND ((p.equipo_local = e.id AND p.goles_local < p.goles_visitante)
                     OR (p.equipo_visitante = e.id AND p.goles_visitante < p.goles_local))
            THEN 1 ELSE 0 END),0) AS partidos_perdidos

        FROM equipos e
        LEFT JOIN partidos p
          ON ( (p.equipo_local = e.id OR p.equipo_visitante = e.id)
               AND p.competition_id = e.competition_id )
        WHERE e.competition_id = :compId
        GROUP BY e.id, e.competition_id
        """, nativeQuery = true)
    int rebuildTable(@Param("compId") int compId);

    /* 3) Lectura ordenada por competición */
    List<LeagueTable> findByCompetitionIdOrderByPointsDescDifferenceDescFavorGoalsDescTeamIdAsc(int competitionId);
}

