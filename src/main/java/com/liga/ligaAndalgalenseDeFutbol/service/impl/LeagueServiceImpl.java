package com.liga.ligaAndalgalenseDeFutbol.service.impl;

import com.liga.ligaAndalgalenseDeFutbol.dto.request.ResultRequest;
import com.liga.ligaAndalgalenseDeFutbol.dto.response.StandingDto;
import com.liga.ligaAndalgalenseDeFutbol.entity.Game;
import com.liga.ligaAndalgalenseDeFutbol.entity.Team;
import com.liga.ligaAndalgalenseDeFutbol.repository.GameRepository;
import com.liga.ligaAndalgalenseDeFutbol.repository.LeagueTableRepository;
import com.liga.ligaAndalgalenseDeFutbol.repository.TeamRepository;
import com.liga.ligaAndalgalenseDeFutbol.service.LeagueService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class LeagueServiceImpl implements LeagueService {

    private final TeamRepository teamRepo;
    private final GameRepository gameRepo;
    private final LeagueTableRepository tableRepo;

    @Transactional
    public void recalcStandingsViaRepo(int compId) {
        tableRepo.wipeTable(compId);
        int inserted = tableRepo.rebuildTable(compId);
        log.info("Standings rebuilt for competition {} -> {} rows", compId, inserted);
    }

    //@PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Transactional
    public void saveResult(ResultRequest req) {
        Game g = gameRepo.findById(req.gameId()).orElseThrow();
        g.setLocalGoals(req.localGoals());
        g.setVisitGoals(req.visitGoals());
        gameRepo.save(g);

        // Recalcular SOLO la competencia del partido
        recalcStandingsViaRepo(g.getCompetitionId());
    }

    /* ========= Lecturas ========= */

    @Transactional(readOnly = true)
    public List<Team> getTeams(int compId) {
        log.info("Entering to method getTeams {}", compId);
        return teamRepo.findByCompetitionIdOrderByName(compId);
    }

    @Transactional(readOnly = true)
    public List<Game> getGames(int compId, int date) {
        log.info("Entering to method getGames {}", compId);
        return gameRepo.findByCompetitionIdAndDateOrderById(compId, date);
    }

    /** Devuelve la tabla ya ordenada + nombre del equipo + posición */
    @Transactional(readOnly = true)
    public List<StandingDto> getStandings(int compId) {
        log.info("Entering to method getStandings {}", compId);
        var rows = tableRepo.findByCompetitionIdOrderByPointsDescDifferenceDescFavorGoalsDescTeamIdAsc(compId);

        // Mapear id->nombre para no hacer N queries
        var teamNames = teamRepo.findByCompetitionIdOrderByName(compId).stream()
                .collect(java.util.stream.Collectors.toMap(Team::getId, Team::getName));

        final List<StandingDto> out = new java.util.ArrayList<>();
        int pos = 1;
        for (var r : rows) {
            out.add(new StandingDto(
                    pos++,
                    r.getTeamId(),
                    teamNames.getOrDefault(r.getTeamId(), "Equipo " + r.getTeamId()),
                    r.getPoints(),
                    r.getMatchesPlayed(),
                    r.getMatchesWon(),
                    r.getMatchesTied(),
                    r.getMatchesLost(),
                    r.getFavorGoals(),
                    r.getAgainstGoals(),
                    r.getDifference()
            ));
        }
        return out;
    }
}