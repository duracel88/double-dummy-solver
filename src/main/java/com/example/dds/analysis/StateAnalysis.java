package com.example.dds.analysis;

import com.example.dds.model.CardGroup;
import com.example.dds.model.Player;

import java.util.Map;

public record StateAnalysis(int declarerTricks,
                            Player leader,
                            Map<CardGroup, FollowerNode> perLeaderChoice) {

    public StateAnalysis {
        perLeaderChoice = Map.copyOf(perLeaderChoice);
    }

    public static StateAnalysis terminal() {
        return new StateAnalysis(0, null, Map.of());
    }
}
