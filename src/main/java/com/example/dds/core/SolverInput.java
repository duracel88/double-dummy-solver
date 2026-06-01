package com.example.dds.core;

import com.example.dds.model.Card;
import com.example.dds.model.Player;
import com.example.dds.model.Trump;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record SolverInput(Map<Player, Set<Card>> hands,
                          Trump trump,
                          Player leader,
                          List<Card> currentTrick) {

    public SolverInput {
        currentTrick = List.copyOf(currentTrick);
    }
}
