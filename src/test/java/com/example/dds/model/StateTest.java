package com.example.dds.model;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import static com.example.dds.model.Player.*;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StateTest {

    @Test
    void tricksRemaining_isHandSize() {
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(new Card(SPADES, ACE), new Card(HEARTS, KING)));
        hands.put(EAST,  Set.of(new Card(SPADES, TWO), new Card(HEARTS, TWO)));
        hands.put(SOUTH, Set.of(new Card(CLUBS, ACE),  new Card(DIAMONDS, KING)));
        hands.put(WEST,  Set.of(new Card(CLUBS, TWO),  new Card(DIAMONDS, TWO)));
        State s = new State(hands, NORTH, NoTrump.INSTANCE);
        assertEquals(2, s.tricksRemaining());
    }
}
