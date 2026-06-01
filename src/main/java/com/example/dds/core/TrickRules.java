package com.example.dds.core;

import com.example.dds.model.Card;
import com.example.dds.model.CardGroup;
import com.example.dds.model.Player;
import com.example.dds.model.Rank;
import com.example.dds.model.State;
import com.example.dds.model.Suit;
import com.example.dds.model.SuitTrump;
import com.example.dds.model.TrickOutcome;
import com.example.dds.model.Trump;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TrickRules {

    private TrickRules() {}

    public static Player winner(List<Card> cards, Player leader, Trump trump) {
        if (cards.size() != 4) {
            throw new IllegalArgumentException("A complete trick has 4 cards, got " + cards.size());
        }

        if (trump instanceof SuitTrump(Suit trumpSuit)) {
            int idx = highestIndexOfSuit(cards, trumpSuit);
            if (idx >= 0) {
                return playerAt(leader, idx);
            }
        }

        Suit suitLed = cards.get(0).suit();
        int idx = highestIndexOfSuit(cards, suitLed);
        return playerAt(leader, idx);
    }

    public static State successor(State state, TrickOutcome outcome) {
        List<Card> cards = outcome.cards();
        Player trickLeader = outcome.leader();
        Player winner = winner(cards, trickLeader, state.trump());

        Map<Player, Set<Card>> newHands = new EnumMap<>(Player.class);
        for (Player p : Player.values()) {
            Set<Card> hand = new HashSet<>(state.hands().get(p));
            newHands.put(p, hand);
        }
        Player current = trickLeader;
        for (Card c : cards) {
            newHands.get(current).remove(c);
            current = current.next();
        }
        Map<Player, Set<Card>> immutable = new EnumMap<>(Player.class);
        for (var e : newHands.entrySet()) {
            immutable.put(e.getKey(), Set.copyOf(e.getValue()));
        }
        return new State(Map.copyOf(immutable), winner, state.trump());
    }

    public static List<CardGroup> legalGroupsFor(State state, Player player, List<Card> playedSoFar) {
        if (playedSoFar.isEmpty()) {
            return groupsAcrossAllSuits(state, player);
        }
        Suit suitLed = playedSoFar.get(0).suit();
        Set<Rank> playerRanksInSuitLed = new HashSet<>();
        for (Card c : state.hands().get(player)) {
            if (c.suit() == suitLed) {
                playerRanksInSuitLed.add(c.rank());
            }
        }
        if (!playerRanksInSuitLed.isEmpty()) {
            Set<Rank> outstanding = outstandingRanks(state, player, suitLed);
            return EquivalenceGroups.forSuit(player, suitLed, playerRanksInSuitLed, outstanding);
        }
        return groupsAcrossAllSuits(state, player);
    }

    private static List<CardGroup> groupsAcrossAllSuits(State state, Player player) {
        List<CardGroup> all = new ArrayList<>();
        for (Suit s : Suit.values()) {
            Set<Rank> ownerRanks = new HashSet<>();
            for (Card c : state.hands().get(player)) {
                if (c.suit() == s) {
                    ownerRanks.add(c.rank());
                }
            }
            if (ownerRanks.isEmpty()) {
                continue;
            }
            Set<Rank> outstanding = outstandingRanks(state, player, s);
            all.addAll(EquivalenceGroups.forSuit(player, s, ownerRanks, outstanding));
        }
        return List.copyOf(all);
    }

    // Outstanding ranks = ranks of OTHER players' cards in this suit, per the trick-start state.
    // Cards played earlier in the CURRENT trick (playedSoFar) are NOT subtracted — per
    // ALGORITHM.md §3.3, equivalence-group cards must yield the same trick outcome, which
    // can only hold if live cards on the table still count as "held by another player".
    // ("Cards already played" in §3.1 refers to PREVIOUS completed tricks, which are
    // already absent from state.hands after each trick's successor() update.)
    private static Set<Rank> outstandingRanks(State state, Player owner, Suit suit) {
        Set<Rank> outstanding = new HashSet<>();
        for (Player p : Player.values()) {
            if (p == owner) {
                continue;
            }
            for (Card c : state.hands().get(p)) {
                if (c.suit() == suit) {
                    outstanding.add(c.rank());
                }
            }
        }
        return outstanding;
    }

    private static int highestIndexOfSuit(List<Card> cards, Suit suit) {
        int bestIdx = -1;
        Rank bestRank = null;
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            if (c.suit() == suit && (bestRank == null || c.rank().compareTo(bestRank) > 0)) {
                bestIdx = i;
                bestRank = c.rank();
            }
        }
        return bestIdx;
    }

    private static Player playerAt(Player leader, int idx) {
        Player p = leader;
        for (int i = 0; i < idx; i++) {
            p = p.next();
        }
        return p;
    }
}
