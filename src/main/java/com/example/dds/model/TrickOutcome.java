package com.example.dds.model;

import java.util.List;

public record TrickOutcome(List<Card> cards, Player leader) {

    public TrickOutcome {
        cards = List.copyOf(cards);
    }
}
