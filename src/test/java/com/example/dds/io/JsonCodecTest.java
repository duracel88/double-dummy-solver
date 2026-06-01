package com.example.dds.io;

import com.example.dds.analysis.StateAnalysis;
import com.example.dds.core.FreshTrickResult;
import com.example.dds.core.SolverInput;
import com.example.dds.model.Card;
import com.example.dds.model.NoTrump;
import com.example.dds.model.SuitTrump;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.example.dds.model.Player.*;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.*;
import static org.junit.jupiter.api.Assertions.*;

class JsonCodecTest {

    private final JsonCodec codec = new JsonCodec();

    @Test
    void parseInput_minimal_freshTrickNT() throws Exception {
        String json = """
                {
                  "hands": {
                    "N": ["SA"],
                    "E": ["SK"],
                    "S": ["SQ"],
                    "W": ["SJ"]
                  },
                  "trump": "NT",
                  "leader": "N",
                  "currentTrick": []
                }
                """;
        SolverInput in = codec.parseInput(json);
        assertEquals(NoTrump.INSTANCE, in.trump());
        assertEquals(NORTH, in.leader());
        assertTrue(in.currentTrick().isEmpty());
        assertTrue(in.hands().get(NORTH).contains(new Card(SPADES, ACE)));
        assertTrue(in.hands().get(EAST).contains(new Card(SPADES, KING)));
    }

    @Test
    void parseInput_suitTrump_andPartialTrick() throws Exception {
        String json = """
                {
                  "hands": {
                    "N": ["HT", "C2"],
                    "E": ["HK", "D2"],
                    "S": ["H7"],
                    "W": ["H4", "S3"]
                  },
                  "trump": "S",
                  "leader": "W",
                  "currentTrick": ["HT", "HK", "H7"]
                }
                """;
        SolverInput in = codec.parseInput(json);
        assertEquals(new SuitTrump(SPADES), in.trump());
        assertEquals(WEST, in.leader());
        assertEquals(3, in.currentTrick().size());
        assertEquals(new Card(HEARTS, TEN), in.currentTrick().get(0));
        assertEquals(new Card(CLUBS, TWO), in.hands().get(NORTH).stream()
                .filter(c -> c.suit() == CLUBS).findFirst().orElseThrow());
    }

    @Test
    void parseInput_acceptsCurrentTrickAbsent() throws Exception {
        String json = """
                {
                  "hands": {
                    "N": ["SA"], "E": ["SK"], "S": ["SQ"], "W": ["SJ"]
                  },
                  "trump": "NT",
                  "leader": "N"
                }
                """;
        SolverInput in = codec.parseInput(json);
        assertTrue(in.currentTrick().isEmpty());
    }

    @Test
    void formatResult_freshTrick_includesDeclarerTricks() throws Exception {
        StateAnalysis a = new StateAnalysis(7, NORTH, Map.of());
        String json = codec.formatResult(new FreshTrickResult(a));
        assertTrue(json.contains("\"declarerTricks\""), "result JSON: " + json);
        assertTrue(json.contains("7"), "result JSON: " + json);
    }

    @Test
    void parseInput_acceptsCompactHandStrings() throws Exception {
        String json = """
                {
                  "hands": {
                    "N": "AKQ - - -",
                    "E": "JT9 - - -",
                    "S": "8765 - - -",
                    "W": "432 - - -"
                  },
                  "trump": "S",
                  "leader": "N"
                }
                """;
        SolverInput in = codec.parseInput(json);
        assertTrue(in.hands().get(NORTH).contains(new Card(SPADES, ACE)));
        assertTrue(in.hands().get(NORTH).contains(new Card(SPADES, QUEEN)));
        assertEquals(3, in.hands().get(NORTH).size());
        assertEquals(4, in.hands().get(SOUTH).size());
    }

    @Test
    void parseInput_mixedArrayAndStringHands_areBothAccepted() throws Exception {
        String json = """
                {
                  "hands": {
                    "N": "A - - -",
                    "E": ["SK"],
                    "S": "Q - - -",
                    "W": ["SJ"]
                  },
                  "trump": "NT",
                  "leader": "N"
                }
                """;
        SolverInput in = codec.parseInput(json);
        assertEquals(java.util.Set.of(new Card(SPADES, ACE)),   in.hands().get(NORTH));
        assertEquals(java.util.Set.of(new Card(SPADES, KING)),  in.hands().get(EAST));
        assertEquals(java.util.Set.of(new Card(SPADES, QUEEN)), in.hands().get(SOUTH));
        assertEquals(java.util.Set.of(new Card(SPADES, JACK)),  in.hands().get(WEST));
    }

    @Test
    void parseInput_rejectsUnknownSuitLetter() {
        String json = """
                {"hands":{"N":["XA"],"E":["SK"],"S":["SQ"],"W":["SJ"]},
                 "trump":"NT","leader":"N"}
                """;
        assertThrows(IllegalArgumentException.class, () -> codec.parseInput(json));
    }
}
