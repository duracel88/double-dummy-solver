package com.example.dds.analysis;

import com.example.dds.model.CardGroup;
import com.example.dds.model.Player;

import java.util.Map;

public record NextFollower(Player follower,
                           Map<CardGroup, FollowerNode> perFollowerChoice,
                           int declarerTricks) implements FollowerNode {

    public NextFollower {
        perFollowerChoice = Map.copyOf(perFollowerChoice);
    }
}
