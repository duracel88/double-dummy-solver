package com.example.dds.model;

import java.util.Comparator;
import java.util.List;

public record CardGroup(Player owner, Suit suit, List<Rank> ranks) {

    public CardGroup {
        ranks = List.copyOf(ranks);
    }

    public Card representative() {
        Rank lowest = ranks.stream().min(Comparator.naturalOrder()).orElseThrow();
        return new Card(suit, lowest);
    }
}
