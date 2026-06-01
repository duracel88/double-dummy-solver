package com.example.dds.core;

import com.example.dds.model.Card;
import com.example.dds.model.NoTrump;
import com.example.dds.model.Player;
import com.example.dds.model.Side;
import com.example.dds.model.State;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import static com.example.dds.model.Player.*;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.SPADES;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SolverProgressTest {

    @Test
    void counters_startAtZero() {
        Solver s = new Solver(Side.NS);
        assertEquals(0, s.statesExplored());
        assertEquals(0, s.cacheHits());
    }

    @Test
    void statesExplored_isOne_forOneCardEnding() {
        // 1-card NT ending: one non-terminal state, recurses to terminal (not counted).
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(new Card(SPADES, ACE)));
        hands.put(EAST,  Set.of(new Card(SPADES, KING)));
        hands.put(SOUTH, Set.of(new Card(SPADES, QUEEN)));
        hands.put(WEST,  Set.of(new Card(SPADES, JACK)));
        State state = new State(hands, NORTH, NoTrump.INSTANCE);

        Solver s = new Solver(Side.NS);
        s.solve(state);

        assertEquals(1, s.statesExplored());
    }

    @Test
    void cacheHits_recordRepeatedLookups() {
        // Solve the same state twice through the same Solver.
        // Second top-level solve() short-circuits via cache hit at the top.
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(new Card(SPADES, ACE)));
        hands.put(EAST,  Set.of(new Card(SPADES, KING)));
        hands.put(SOUTH, Set.of(new Card(SPADES, QUEEN)));
        hands.put(WEST,  Set.of(new Card(SPADES, JACK)));
        State state = new State(hands, NORTH, NoTrump.INSTANCE);

        Solver s = new Solver(Side.NS);
        s.solve(state);
        long misses1 = s.statesExplored();
        s.solve(state);  // should hit cache
        assertEquals(misses1, s.statesExplored(), "second solve should not add misses");
        assertTrue(s.cacheHits() >= 1);
    }
}
