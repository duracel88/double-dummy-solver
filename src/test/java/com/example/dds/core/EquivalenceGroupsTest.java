package com.example.dds.core;

import com.example.dds.model.CardGroup;
import com.example.dds.model.Rank;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static com.example.dds.model.Player.NORTH;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.SPADES;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquivalenceGroupsTest {

    @Test
    void qjt_withNothingOutstanding_isOneGroup() {
        List<CardGroup> groups = EquivalenceGroups.forSuit(
                NORTH, SPADES,
                List.of(QUEEN, JACK, TEN),
                Set.of());
        assertEquals(1, groups.size());
        assertRanks(groups.get(0), QUEEN, JACK, TEN);
    }

    @Test
    void qt_withJackPlayedOut_isOneGroup() {
        // J is "played out" — not in any other hand → does not split.
        List<CardGroup> groups = EquivalenceGroups.forSuit(
                NORTH, SPADES,
                List.of(QUEEN, TEN),
                Set.of());  // outstanding = ranks held by other players, J was played
        assertEquals(1, groups.size());
        assertRanks(groups.get(0), QUEEN, TEN);
    }

    @Test
    void qt_withJackOutstanding_isTwoGroups() {
        List<CardGroup> groups = EquivalenceGroups.forSuit(
                NORTH, SPADES,
                List.of(QUEEN, TEN),
                Set.of(JACK));
        assertEquals(2, groups.size());
        assertRanks(groups.get(0), QUEEN);
        assertRanks(groups.get(1), TEN);
    }

    @Test
    void ak54_withQueenOutstanding_isTwoGroups() {
        // A K 5 4 ; Q held by opponent; J T 9 8 7 6 played out
        List<CardGroup> groups = EquivalenceGroups.forSuit(
                NORTH, SPADES,
                List.of(ACE, KING, FIVE, FOUR),
                Set.of(QUEEN));
        assertEquals(2, groups.size());
        assertRanks(groups.get(0), ACE, KING);
        assertRanks(groups.get(1), FIVE, FOUR);
    }

    @Test
    void ak54_withEverythingPlayedOut_isOneGroup() {
        List<CardGroup> groups = EquivalenceGroups.forSuit(
                NORTH, SPADES,
                List.of(ACE, KING, FIVE, FOUR),
                Set.of());
        assertEquals(1, groups.size());
        assertRanks(groups.get(0), ACE, KING, FIVE, FOUR);
    }

    @Test
    void emptyHand_givesNoGroups() {
        List<CardGroup> groups = EquivalenceGroups.forSuit(
                NORTH, SPADES, List.of(), Set.of(ACE, KING));
        assertTrue(groups.isEmpty());
    }

    private static void assertRanks(CardGroup group, Rank... expected) {
        assertEquals(List.of(expected), group.ranks());
    }
}
