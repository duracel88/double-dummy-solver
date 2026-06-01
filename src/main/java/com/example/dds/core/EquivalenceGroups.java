package com.example.dds.core;

import com.example.dds.model.CardGroup;
import com.example.dds.model.Player;
import com.example.dds.model.Rank;
import com.example.dds.model.Suit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public final class EquivalenceGroups {

    private EquivalenceGroups() {}

    public static List<CardGroup> forSuit(Player owner,
                                          Suit suit,
                                          Collection<Rank> ownerRanks,
                                          Collection<Rank> outstandingRanks) {
        if (ownerRanks.isEmpty()) {
            return List.of();
        }

        List<Rank> sorted = new ArrayList<>(ownerRanks);
        sorted.sort(Comparator.reverseOrder());

        List<CardGroup> result = new ArrayList<>();
        List<Rank> current = new ArrayList<>();
        current.add(sorted.get(0));

        for (int i = 1; i < sorted.size(); i++) {
            Rank higher = sorted.get(i - 1);
            Rank lower = sorted.get(i);
            boolean splitterBetween = outstandingRanks.stream()
                    .anyMatch(r -> r.compareTo(lower) > 0 && r.compareTo(higher) < 0);
            if (splitterBetween) {
                result.add(new CardGroup(owner, suit, current));
                current = new ArrayList<>();
            }
            current.add(lower);
        }
        result.add(new CardGroup(owner, suit, current));
        return List.copyOf(result);
    }
}
