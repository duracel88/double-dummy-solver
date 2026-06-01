package com.example.dds.model;

import org.junit.jupiter.api.Test;

import static com.example.dds.model.Rank.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RankTest {

    @Test
    void aceIsHighestKingNext() {
        assertTrue(ACE.compareTo(KING) > 0);
        assertTrue(KING.compareTo(QUEEN) > 0);
        assertTrue(QUEEN.compareTo(JACK) > 0);
        assertTrue(JACK.compareTo(TEN) > 0);
    }

    @Test
    void twoIsLowest() {
        for (Rank r : values()) {
            if (r != TWO) {
                assertTrue(r.compareTo(TWO) > 0, r + " should be greater than TWO");
            }
        }
    }
}
