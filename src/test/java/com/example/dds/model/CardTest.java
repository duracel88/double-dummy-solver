package com.example.dds.model;

import org.junit.jupiter.api.Test;

import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardTest {

    @Test
    void comparesByRankWithinSameSuit() {
        Card sa = new Card(SPADES, ACE);
        Card sk = new Card(SPADES, KING);
        assertTrue(sa.compareTo(sk) > 0);
        assertTrue(sk.compareTo(sa) < 0);
    }

    @Test
    void comparesBySuitFirst() {
        Card s2 = new Card(SPADES, TWO);
        Card ha = new Card(HEARTS, ACE);
        assertTrue(s2.compareTo(ha) > 0, "SPADES sorts after HEARTS");
    }

    @Test
    void equalCardsCompareEqual() {
        Card a = new Card(CLUBS, FIVE);
        Card b = new Card(CLUBS, FIVE);
        assertTrue(a.compareTo(b) == 0);
    }
}
