package com.example.dds.cli;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @Test
    void run_oneCardEnding_returnsDeclarerTricksOne() throws Exception {
        String input = """
                {
                  "hands": {
                    "N": ["SA"], "E": ["SK"], "S": ["SQ"], "W": ["SJ"]
                  },
                  "trump": "NT",
                  "leader": "N",
                  "currentTrick": []
                }
                """;
        String output = Main.run(input);
        // Declarer side = leader's side (NS). N's SA wins → declarerTricks = 1.
        assertTrue(output.contains("\"declarerTricks\":1"),
                "expected declarerTricks=1 in: " + output);
        assertTrue(output.contains("\"type\":\"freshTrick\""), "got: " + output);
    }

    @Test
    void run_partialTrick_returnsPartialTrickResult() throws Exception {
        // m=3, W to play
        String input = """
                {
                  "hands": {
                    "N": [], "E": [], "S": [], "W": ["S4"]
                  },
                  "trump": "NT",
                  "leader": "W",
                  "currentTrick": ["SA", "S2", "S3"]
                }
                """;
        String output = Main.run(input);
        assertTrue(output.contains("\"type\":\"partialTrick\""), "got: " + output);
    }
}
