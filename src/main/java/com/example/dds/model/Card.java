package com.example.dds.model;

import java.util.Comparator;

public record Card(Suit suit, Rank rank) implements Comparable<Card> {

    private static final Comparator<Card> NATURAL =
            Comparator.comparing(Card::suit).thenComparing(Card::rank);

    @Override
    public int compareTo(Card o) {
        return NATURAL.compare(this, o);
    }
}
