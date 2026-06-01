package com.example.dds.io;

import com.example.dds.analysis.FollowerNode;
import com.example.dds.analysis.NextFollower;
import com.example.dds.analysis.StateAnalysis;
import com.example.dds.analysis.TrickComplete;
import com.example.dds.core.FreshTrickResult;
import com.example.dds.core.PartialTrickResult;
import com.example.dds.core.SolveBoardResult;
import com.example.dds.core.SolverInput;
import com.example.dds.model.Card;
import com.example.dds.model.CardGroup;
import com.example.dds.model.NoTrump;
import com.example.dds.model.Player;
import com.example.dds.model.Rank;
import com.example.dds.model.Suit;
import com.example.dds.model.SuitTrump;
import com.example.dds.model.Trump;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class JsonCodec {

    private final ObjectMapper mapper = new ObjectMapper();

    public SolverInput parseInput(String json) throws IOException {
        JsonNode root = mapper.readTree(json);

        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        JsonNode handsNode = root.required("hands");
        for (Player p : Player.values()) {
            JsonNode handNode = handsNode.required(playerKey(p));
            hands.put(p, parseHand(handNode));
        }

        Trump trump = parseTrump(root.required("trump").asText());
        Player leader = parsePlayer(root.required("leader").asText());

        List<Card> currentTrick = new ArrayList<>();
        JsonNode ct = root.get("currentTrick");
        if (ct != null && !ct.isNull()) {
            for (JsonNode c : ct) {
                currentTrick.add(parseCard(c.asText()));
            }
        }

        return new SolverInput(hands, trump, leader, currentTrick);
    }

    public String formatResult(SolveBoardResult result) throws IOException {
        ObjectNode root = mapper.createObjectNode();
        switch (result) {
            case FreshTrickResult ftr -> writeFresh(ftr.analysis(), root);
            case PartialTrickResult ptr -> writePartial(ptr.node(), root);
        }
        return mapper.writeValueAsString(root);
    }

    private void writeFresh(StateAnalysis a, ObjectNode root) {
        root.put("type", "freshTrick");
        root.put("declarerTricks", a.declarerTricks());
        if (a.leader() != null) {
            root.put("leader", playerKey(a.leader()));
        }
        ObjectNode perLeader = root.putObject("perLeaderChoice");
        for (var entry : a.perLeaderChoice().entrySet()) {
            perLeader.put(formatGroup(entry.getKey()), entry.getValue().declarerTricks());
        }
    }

    private void writePartial(FollowerNode node, ObjectNode root) {
        root.put("type", "partialTrick");
        switch (node) {
            case NextFollower nf -> {
                root.put("follower", playerKey(nf.follower()));
                root.put("declarerTricks", nf.declarerTricks());
                ObjectNode perFollower = root.putObject("perFollowerChoice");
                for (var entry : nf.perFollowerChoice().entrySet()) {
                    perFollower.put(formatGroup(entry.getKey()), entry.getValue().declarerTricks());
                }
            }
            case TrickComplete tc -> {
                root.put("winner", playerKey(tc.winner()));
                root.put("declarerTricks", tc.declarerTricks());
                root.put("declarerWonThisTrick", tc.declarerWonThisTrick());
            }
        }
    }

    private static Set<Card> parseHand(JsonNode handNode) {
        if (handNode.isTextual()) {
            return HandString.parse(handNode.asText());
        }
        if (handNode.isArray()) {
            Set<Card> cards = new HashSet<>();
            for (JsonNode c : handNode) {
                cards.add(parseCard(c.asText()));
            }
            return cards;
        }
        throw new IllegalArgumentException(
                "hand must be an array of card strings or a compact \"S H D C\" string, got: " + handNode);
    }

    private static Card parseCard(String s) {
        if (s == null || s.length() != 2) {
            throw new IllegalArgumentException("Invalid card: " + s);
        }
        return new Card(parseSuitLetter(s.charAt(0)), parseRankLetter(s.charAt(1)));
    }

    private static Suit parseSuitLetter(char c) {
        return switch (Character.toUpperCase(c)) {
            case 'S' -> Suit.SPADES;
            case 'H' -> Suit.HEARTS;
            case 'D' -> Suit.DIAMONDS;
            case 'C' -> Suit.CLUBS;
            default -> throw new IllegalArgumentException("Unknown suit letter: " + c);
        };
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

    private static Trump parseTrump(String s) {
        if (s.equalsIgnoreCase("NT")) {
            return NoTrump.INSTANCE;
        }
        if (s.length() != 1) {
            throw new IllegalArgumentException("Invalid trump: " + s);
        }
        return new SuitTrump(parseSuitLetter(s.charAt(0)));
    }

    private static Player parsePlayer(String s) {
        return switch (s.toUpperCase()) {
            case "N" -> Player.NORTH;
            case "E" -> Player.EAST;
            case "S" -> Player.SOUTH;
            case "W" -> Player.WEST;
            default -> throw new IllegalArgumentException("Unknown player: " + s);
        };
    }

    private static String playerKey(Player p) {
        return switch (p) {
            case NORTH -> "N";
            case EAST -> "E";
            case SOUTH -> "S";
            case WEST -> "W";
        };
    }

    private static char suitLetter(Suit s) {
        return switch (s) {
            case SPADES -> 'S';
            case HEARTS -> 'H';
            case DIAMONDS -> 'D';
            case CLUBS -> 'C';
        };
    }

    private static char rankLetter(Rank r) {
        return switch (r) {
            case TWO -> '2';
            case THREE -> '3';
            case FOUR -> '4';
            case FIVE -> '5';
            case SIX -> '6';
            case SEVEN -> '7';
            case EIGHT -> '8';
            case NINE -> '9';
            case TEN -> 'T';
            case JACK -> 'J';
            case QUEEN -> 'Q';
            case KING -> 'K';
            case ACE -> 'A';
        };
    }

    private static String formatGroup(CardGroup g) {
        StringBuilder sb = new StringBuilder();
        sb.append(suitLetter(g.suit())).append('-');
        for (Rank r : g.ranks()) {
            sb.append(rankLetter(r));
        }
        return sb.toString();
    }
}
