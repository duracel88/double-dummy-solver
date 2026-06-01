package com.example.dds.core;

import com.example.dds.model.Card;
import com.example.dds.model.NoTrump;
import com.example.dds.model.SuitTrump;
import com.example.dds.model.Trump;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.dds.model.Player.*;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TrickRulesWinnerTest {

    private static final Trump NT = NoTrump.INSTANCE;
    private static final Trump SPADES_TRUMP = new SuitTrump(SPADES);

    @Test
    void nt_allFollowSuit_highestOfSuitLedWins() {
        // Leader N plays SA; everyone follows.
        var trick = List.of(card(SPADES, ACE), card(SPADES, TWO),
                            card(SPADES, THREE), card(SPADES, FOUR));
        assertEquals(NORTH, TrickRules.winner(trick, NORTH, NT));
    }

    @Test
    void nt_discardCannotWin() {
        // N leads SA, E follows S2, S discards HA, W follows S3 → N wins with SA.
        var trick = List.of(card(SPADES, ACE), card(SPADES, TWO),
                            card(HEARTS, ACE), card(SPADES, THREE));
        assertEquals(NORTH, TrickRules.winner(trick, NORTH, NT));
    }

    @Test
    void trump_singleRuffWins() {
        // N leads HA, E follows HK, S ruffs with S2, W follows HQ → S wins.
        var trick = List.of(card(HEARTS, ACE), card(HEARTS, KING),
                            card(SPADES, TWO), card(HEARTS, QUEEN));
        assertEquals(SOUTH, TrickRules.winner(trick, NORTH, SPADES_TRUMP));
    }

    @Test
    void trump_highestTrumpWinsOverLowerTrumps() {
        // All four play trumps (e.g., trump suit was led).
        var trick = List.of(card(SPADES, TWO), card(SPADES, THREE),
                            card(SPADES, FOUR), card(SPADES, ACE));
        assertEquals(WEST, TrickRules.winner(trick, NORTH, SPADES_TRUMP));
    }

    @Test
    void leaderOffsetAttributesPlayerCorrectly() {
        // Leader = EAST, sequence is E, S, W, N.
        var trick = List.of(card(DIAMONDS, ACE), card(DIAMONDS, KING),
                            card(DIAMONDS, QUEEN), card(DIAMONDS, JACK));
        assertEquals(EAST, TrickRules.winner(trick, EAST, NT));
    }

    @Test
    void noTrumpPlayed_inTrumpContract_highestOfSuitLedWins() {
        // Trump is SPADES, but nobody plays trumps; suit-led DA wins.
        var trick = List.of(card(DIAMONDS, ACE), card(DIAMONDS, KING),
                            card(HEARTS, ACE), card(DIAMONDS, TWO));
        assertEquals(NORTH, TrickRules.winner(trick, NORTH, SPADES_TRUMP));
    }

    private static Card card(com.example.dds.model.Suit s, com.example.dds.model.Rank r) {
        return new Card(s, r);
    }
}
