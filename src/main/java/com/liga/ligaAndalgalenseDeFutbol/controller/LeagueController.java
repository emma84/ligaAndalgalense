package com.liga.ligaAndalgalenseDeFutbol.controller;

import com.liga.ligaAndalgalenseDeFutbol.dto.request.ResultRequest;
import com.liga.ligaAndalgalenseDeFutbol.dto.response.StandingDto;
import com.liga.ligaAndalgalenseDeFutbol.entity.Game;
import com.liga.ligaAndalgalenseDeFutbol.entity.Team;
import com.liga.ligaAndalgalenseDeFutbol.service.LeagueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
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

    @PostMapping("/results")
    public void postResult(@RequestBody ResultRequest req) {
        service.saveResult(req);
    }
}

