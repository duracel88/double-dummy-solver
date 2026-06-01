package com.example.dds.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrumpTest {

    @Test
    void patternMatchesSuitTrumpAndNoTrump() {
        Trump t1 = new SuitTrump(Suit.SPADES);
        Trump t2 = NoTrump.INSTANCE;
        assertEquals("SPADES", describe(t1));
        assertEquals("NT", describe(t2));
    }

    private static String describe(Trump t) {
        return switch (t) {
            case SuitTrump(Suit s) -> s.name();
            case NoTrump nt -> "NT";
        };
    }
}
