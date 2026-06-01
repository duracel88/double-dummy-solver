package com.example.dds.io;

import com.example.dds.model.Card;
import com.example.dds.model.Rank;
import com.example.dds.model.Suit;

import java.util.HashSet;
import java.util.Set;

public final class HandString {

    private static final Suit[] ORDER = { Suit.SPADES, Suit.HEARTS, Suit.DIAMONDS, Suit.CLUBS };

    private HandString() {}

    public static Set<Card> parse(String s) {
        if (s == null) {
            throw new IllegalArgumentException("hand string is null");
        }
        String[] tokens = s.trim().split("\\s+");
        if (tokens.length != 4) {
            throw new IllegalArgumentException(
                    "expected 4 suit tokens (S H D C), got " + tokens.length + ": " + s);
        }
        Set<Card> result = new HashSet<>();
        for (int i = 0; i < 4; i++) {
            String tok = tokens[i];
            if (tok.equals("-")) {
                continue;
            }
            for (char c : tok.toCharArray()) {
                result.add(new Card(ORDER[i], parseRankLetter(c)));
            }
        }
        return result;
    }

    private static Rank parseRankLetter(char c) {
        return switch (Character.toUpperCase(c)) {
            case '2' -> Rank.TWO;
            case '3' -> Rank.THREE;
            case '4' -> Rank.FOUR;
            case '5' -> Rank.FIVE;
            case '6' -> Rank.SIX;
            case '7' -> Rank.SEVEN;
            case '8' -> Rank.EIGHT;
            case '9' -> Rank.NINE;
            case 'T' -> Rank.TEN;
            case 'J' -> Rank.JACK;
            case 'Q' -> Rank.QUEEN;
            case 'K' -> Rank.KING;
            case 'A' -> Rank.ACE;
            default -> throw new IllegalArgumentException("Unknown rank letter: " + c);
        };
    }
}
