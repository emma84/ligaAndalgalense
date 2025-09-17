package com.liga.ligaAndalgalenseDeFutbol.controller;

import com.liga.ligaAndalgalenseDeFutbol.dto.request.ResultRequest;
import com.liga.ligaAndalgalenseDeFutbol.dto.response.StandingDto;
import com.liga.ligaAndalgalenseDeFutbol.entity.Game;
import com.liga.ligaAndalgalenseDeFutbol.entity.Team;
import com.liga.ligaAndalgalenseDeFutbol.service.LeagueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class LeagueController {

    private final LeagueService service;

    @GetMapping("/teams")
    public List<Team>teams(@RequestParam(name = "competitionId", defaultValue = "1") int competitionId) {
        return service.getTeams(competitionId);
    }

    @GetMapping("/games")
    public List<Game>games(@RequestParam(name = "competitionId", defaultValue = "1") int competitionId,
            @RequestParam(name = "date") int date) {
        return service.getGames(competitionId, date);
    }

    @GetMapping("/standings")
    public List<StandingDto>standings(@RequestParam(name = "competitionId", defaultValue = "1") int competitionId) {
        return service.getStandings(competitionId);
    }

    //@PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/results")
    public ResponseEntity<Void> postResult(@RequestBody ResultRequest req) {
        log.info("Controller /api/results recibido: gameId={} lg={} vg={}",
                req.gameId(), req.localGoals(), req.visitGoals());
        service.saveResult(req);
        return ResponseEntity.noContent().build();
    }
}

