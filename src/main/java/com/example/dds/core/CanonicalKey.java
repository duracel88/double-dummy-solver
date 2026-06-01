package com.example.dds.core;

import com.example.dds.model.Card;
import com.example.dds.model.Player;
import com.example.dds.model.State;
import com.example.dds.model.Trump;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public record CanonicalKey(List<Card> north,
                           List<Card> east,
                           List<Card> south,
                           List<Card> west,
                           Player leader,
                           Trump trump) {

    public CanonicalKey {
        north = List.copyOf(north);
        east = List.copyOf(east);
        south = List.copyOf(south);
        west = List.copyOf(west);
    }

    public static CanonicalKey from(State state) {
        return new CanonicalKey(
                sorted(state.hands().get(Player.NORTH)),
                sorted(state.hands().get(Player.EAST)),
                sorted(state.hands().get(Player.SOUTH)),
                sorted(state.hands().get(Player.WEST)),
                state.leader(),
                state.trump());
    }

    private static List<Card> sorted(Set<Card> cards) {
        List<Card> list = new ArrayList<>(cards);
        Collections.sort(list);
        return list;
    }
}
