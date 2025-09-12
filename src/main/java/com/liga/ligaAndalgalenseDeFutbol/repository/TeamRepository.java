package com.liga.ligaAndalgalenseDeFutbol.repository;

import com.liga.ligaAndalgalenseDeFutbol.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Integer> {

    List<Team> findAllByOrderByNameAsc();
    boolean existsByName(String name);
    List<Team> findByCompetitionIdOrderByName(Integer competitionId);
}
