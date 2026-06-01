package com.example.dds.core;

import com.example.dds.model.Card;
import com.example.dds.model.CardGroup;
import com.example.dds.model.NoTrump;
import com.example.dds.model.Player;
import com.example.dds.model.State;
import com.example.dds.model.Suit;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.example.dds.model.Player.*;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrickRulesLegalGroupsTest {

    @Test
    void leader_withEmptyPlayedSoFar_getsGroupsAcrossAllSuits() {
        // N: SA, HA, DA, CA — one card per suit.
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(new Card(SPADES, ACE), new Card(HEARTS, ACE),
                                new Card(DIAMONDS, ACE), new Card(CLUBS, ACE)));
        hands.put(EAST,  Set.of(new Card(SPADES, TWO), new Card(HEARTS, TWO),
                                new Card(DIAMONDS, TWO), new Card(CLUBS, TWO)));
        hands.put(SOUTH, Set.of(new Card(SPADES, THREE), new Card(HEARTS, THREE),
                                new Card(DIAMONDS, THREE), new Card(CLUBS, THREE)));
        hands.put(WEST,  Set.of(new Card(SPADES, FOUR), new Card(HEARTS, FOUR),
                                new Card(DIAMONDS, FOUR), new Card(CLUBS, FOUR)));
        State state = new State(hands, NORTH, NoTrump.INSTANCE);

        List<CardGroup> groups = TrickRules.legalGroupsFor(state, NORTH, List.of());

        Set<Suit> suits = new HashSet<>();
        for (CardGroup g : groups) suits.add(g.suit());
        assertEquals(Set.of(SPADES, HEARTS, DIAMONDS, CLUBS), suits);
        assertEquals(4, groups.size());
    }

    @Test
    void follower_withSuitLed_mustFollowSuit() {
        // N led SA; E holds S2, H7 — E must play S2.
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(new Card(SPADES, ACE)));    // already played SA below
        hands.put(EAST,  Set.of(new Card(SPADES, TWO), new Card(HEARTS, SEVEN)));
        hands.put(SOUTH, Set.of(new Card(SPADES, THREE), new Card(HEARTS, EIGHT)));
        hands.put(WEST,  Set.of(new Card(SPADES, FOUR), new Card(HEARTS, NINE)));
        State state = new State(hands, NORTH, NoTrump.INSTANCE);

        List<CardGroup> groups = TrickRules.legalGroupsFor(
                state, EAST, List.of(new Card(SPADES, ACE)));

        assertEquals(1, groups.size());
        assertEquals(SPADES, groups.get(0).suit());
        assertEquals(List.of(TWO), groups.get(0).ranks());
    }

    @Test
    void follower_voidInSuitLed_getsGroupsAcrossAllSuits() {
        // N leads SA; S has no spades, holds HK, DQ.
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(new Card(SPADES, ACE)));
        hands.put(EAST,  Set.of(new Card(SPADES, TWO)));
        hands.put(SOUTH, Set.of(new Card(HEARTS, KING), new Card(DIAMONDS, QUEEN)));
        hands.put(WEST,  Set.of(new Card(SPADES, THREE)));
        State state = new State(hands, NORTH, NoTrump.INSTANCE);

        List<CardGroup> groups = TrickRules.legalGroupsFor(
                state, SOUTH,
                List.of(new Card(SPADES, ACE), new Card(SPADES, TWO)));

        Set<Suit> suits = new HashSet<>();
        for (CardGroup g : groups) suits.add(g.suit());
        assertTrue(suits.contains(HEARTS));
        assertTrue(suits.contains(DIAMONDS));
        assertEquals(2, groups.size());
    }

    @Test
    void cardsLiveInCurrentTrick_stillSplitEquivalenceGroups() {
        // Order: S leads, then W, then N, then E. S led SK, W played SJ, N played SA.
        // E to play 4th, holding SQ, ST. SJ is "in playedSoFar" but still in W's
        // state.hands. Per ALGORITHM.md §3.1/§3.3, equivalence is computed against
        // trick-start state.hands, so J STILL splits Q and T — E has two groups.
        // (If they merged, the algorithm could treat SQ as equivalent to ST against
        // the J on the table, which is false: SQ would beat SJ, ST would lose to it.)
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(new Card(SPADES, ACE)));
        hands.put(EAST,  Set.of(new Card(SPADES, QUEEN), new Card(SPADES, TEN)));
        hands.put(SOUTH, Set.of(new Card(SPADES, KING)));
        hands.put(WEST,  Set.of(new Card(SPADES, JACK)));
        State state = new State(hands, SOUTH, NoTrump.INSTANCE);

        List<Card> playedSoFar = List.of(
                new Card(SPADES, KING),
                new Card(SPADES, JACK),
                new Card(SPADES, ACE));
        List<CardGroup> groups = TrickRules.legalGroupsFor(state, EAST, playedSoFar);

        assertEquals(2, groups.size());
        assertEquals(SPADES, groups.get(0).suit());
        assertEquals(List.of(QUEEN), groups.get(0).ranks());
        assertEquals(List.of(TEN), groups.get(1).ranks());
    }
}
