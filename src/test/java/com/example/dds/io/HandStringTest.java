package com.example.dds.io;

import com.example.dds.model.Card;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.*;
import static org.junit.jupiter.api.Assertions.*;

class HandStringTest {

    @Test
    void parses_fourSuits_inOrderSpadesHeartsDiamondsClubs() {
        Set<Card> hand = HandString.parse("AKQ 5432 KJT987 -");
        assertEquals(Set.of(
                new Card(SPADES, ACE), new Card(SPADES, KING), new Card(SPADES, QUEEN),
                new Card(HEARTS, FIVE), new Card(HEARTS, FOUR), new Card(HEARTS, THREE), new Card(HEARTS, TWO),
                new Card(DIAMONDS, KING), new Card(DIAMONDS, JACK), new Card(DIAMONDS, TEN),
                new Card(DIAMONDS, NINE), new Card(DIAMONDS, EIGHT), new Card(DIAMONDS, SEVEN)
        ), hand);
    }

    @Test
    void dash_meansVoid() {
        Set<Card> hand = HandString.parse("- - - A");
        assertEquals(Set.of(new Card(CLUBS, ACE)), hand);
    }

    @Test
    void allVoid_givesEmptyHand() {
        assertEquals(Set.of(), HandString.parse("- - - -"));
    }

    @Test
    void toleratesExtraInternalWhitespace() {
        Set<Card> a = HandString.parse("AKQ 5432 KJT987 -");
        Set<Card> b = HandString.parse("AKQ  5432   KJT987  -");
        assertEquals(a, b);
    }

    @Test
    void caseInsensitiveRanks() {
        Set<Card> a = HandString.parse("akq 5432 kjt987 -");
        Set<Card> b = HandString.parse("AKQ 5432 KJT987 -");
        assertEquals(a, b);
    }

    @Test
    void rejectsWrongTokenCount() {
        assertThrows(IllegalArgumentException.class,
                () -> HandString.parse("AKQ 5432 KJT987"));
        assertThrows(IllegalArgumentException.class,
                () -> HandString.parse("AKQ 5432 KJT987 - X"));
    }

    @Test
    void rejectsInvalidRankLetter() {
        assertThrows(IllegalArgumentException.class,
                () -> HandString.parse("AKQX 5432 KJT987 -"));
    }
}
