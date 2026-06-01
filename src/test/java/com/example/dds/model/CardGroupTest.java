package com.example.dds.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.dds.model.Player.NORTH;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.SPADES;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CardGroupTest {

    @Test
    void representative_isLowestRankedCardInGroup() {
        CardGroup g = new CardGroup(NORTH, SPADES, List.of(QUEEN, JACK, TEN));
        assertEquals(new Card(SPADES, TEN), g.representative());
    }

    @Test
    void representative_worksRegardlessOfRankOrderInInput() {
        CardGroup g = new CardGroup(NORTH, SPADES, List.of(TEN, QUEEN, JACK));
        assertEquals(new Card(SPADES, TEN), g.representative());
    }

    @Test
    void singletonGroup_representativeIsThatCard() {
        CardGroup g = new CardGroup(NORTH, SPADES, List.of(ACE));
        assertEquals(new Card(SPADES, ACE), g.representative());
    }
}
