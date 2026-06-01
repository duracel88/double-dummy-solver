package com.example.dds.model;

import java.util.Map;
import java.util.Set;

public record State(Map<Player, Set<Card>> hands, Player leader, Trump trump) {

    public int tricksRemaining() {
        return hands.get(leader).size();
    }
}
