package com.example.dds.core;

import com.example.dds.analysis.StateAnalysis;
import com.example.dds.model.Card;
import com.example.dds.model.NoTrump;
import com.example.dds.model.Player;
import com.example.dds.model.State;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.example.dds.model.Player.*;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.*;
import static org.junit.jupiter.api.Assertions.*;

class TranspositionTableTest {

    @Test
    void hitsOnSameHandDistribution_regardlessOfSetInsertionOrder() {
        State s1 = makeState(new LinkedHashSet<>(),
                new Card(SPADES, ACE), new Card(HEARTS, TWO),
                new Card(SPADES, KING), new Card(HEARTS, THREE));
        // Same hands but inserted in different order
        State s2 = makeState(new HashSet<>(),
                new Card(HEARTS, TWO), new Card(SPADES, ACE),
                new Card(HEARTS, THREE), new Card(SPADES, KING));

        TranspositionTable t = new TranspositionTable();
        StateAnalysis dummy = StateAnalysis.terminal();
        t.put(s1, dummy);

        Optional<StateAnalysis> got = t.get(s2);
        assertTrue(got.isPresent(), "expected cache hit on equivalent state");
        assertSame(dummy, got.get());
    }

    @Test
    void differentLeaderProducesDifferentKey() {
        State a = singleCardState(NORTH);
        State b = singleCardState(EAST);
        TranspositionTable t = new TranspositionTable();
        t.put(a, StateAnalysis.terminal());
        assertTrue(t.get(b).isEmpty());
    }

    private static State makeState(Set<Card> _hint, Card n1, Card n2, Card s1, Card s2) {
        // 2-card endings: N and S have 2 each; E and W have 2 each; we just want some valid State.
        // For this test we don't care about legality — just that hand contents are equal.
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        Set<Card> north = new LinkedHashSet<>();
        north.add(n1); north.add(n2);
        Set<Card> south = new LinkedHashSet<>();
        south.add(s1); south.add(s2);
        hands.put(NORTH, north);
        hands.put(EAST,  Set.of(new Card(CLUBS, TWO),    new Card(DIAMONDS, TWO)));
        hands.put(SOUTH, south);
        hands.put(WEST,  Set.of(new Card(CLUBS, THREE),  new Card(DIAMONDS, THREE)));
        return new State(hands, NORTH, NoTrump.INSTANCE);
    }

    private static State singleCardState(Player leader) {
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(new Card(SPADES, ACE)));
        hands.put(EAST,  Set.of(new Card(SPADES, KING)));
        hands.put(SOUTH, Set.of(new Card(SPADES, QUEEN)));
        hands.put(WEST,  Set.of(new Card(SPADES, JACK)));
        return new State(hands, leader, NoTrump.INSTANCE);
    }
}
