package com.liga.ligaAndalgalenseDeFutbol.repository;

import com.liga.ligaAndalgalenseDeFutbol.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameRepository extends JpaRepository<Game, Integer> {

    // Lista los partidos/slots de una fecha (jornada)
    List<Game> findByDateOrderByIdAsc(Integer date);

    // (Opcional) Buscar todos los de un equipo (como local o visitante)
    List<Game> findByLocalTeamOrVisitTeamOrderByDateAsc(Integer localTeam, Integer visitTeam);

    List<Game> findByCompetitionIdAndDateOrderById(Integer competitionId, Integer date);
}
