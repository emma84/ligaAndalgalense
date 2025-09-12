package com.liga.ligaAndalgalenseDeFutbol.dto.request;

import lombok.Builder;

@Builder
public record ResultRequest(Integer gameId, Integer localGoals, Integer visitGoals) {

}
