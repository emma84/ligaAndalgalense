package com.liga.ligaAndalgalenseDeFutbol.service;

import com.liga.ligaAndalgalenseDeFutbol.dto.request.ResultRequest;
import com.liga.ligaAndalgalenseDeFutbol.dto.response.StandingDto;
import com.liga.ligaAndalgalenseDeFutbol.entity.Game;
import com.liga.ligaAndalgalenseDeFutbol.entity.Team;

import java.util.List;

public interface LeagueService {

    void saveResult(ResultRequest req);

    List<Team> getTeams(int competitionId);

    List<Game> getGames(int competitionId, int date);

    List<StandingDto> getStandings(int competitionId);
}
