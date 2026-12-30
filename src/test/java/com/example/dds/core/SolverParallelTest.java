package com.example.dds.core;

import com.example.dds.analysis.StateAnalysis;
import com.example.dds.model.Card;
import com.example.dds.model.NoTrump;
import com.example.dds.model.Player;
import com.example.dds.model.SuitTrump;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.example.dds.model.Player.*;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.*;
import static org.junit.jupiter.api.Assertions.*;

class SolverParallelTest {

    @Test
    void parallel_matchesSequential_oneCardNT() {
        SolverInput in = input(NORTH, NoTrump.INSTANCE,
                Set.of(new Card(SPADES, ACE)),
                Set.of(new Card(SPADES, KING)),
                Set.of(new Card(SPADES, QUEEN)),
                Set.of(new Card(SPADES, JACK)));
        assertSameDeclarerTricks(in);
    }

    @Test
    void parallel_matchesSequential_threeCardSpadeTrump() {
        // The "duck the J" position from earlier.
        SolverInput in = input(SOUTH, new SuitTrump(SPADES),
                Set.of(new Card(SPADES, ACE), new Card(SPADES, QUEEN), new Card(SPADES, TEN)),
                Set.of(new Card(SPADES, SEVEN), new Card(CLUBS, TWO), new Card(DIAMONDS, THREE)),
                Set.of(new Card(SPADES, JACK), new Card(SPADES, NINE), new Card(SPADES, EIGHT)),
                Set.of(new Card(SPADES, SIX), new Card(SPADES, KING), new Card(DIAMONDS, TWO)));

        SolveBoardResult seq = Solver.solveBoard(in);
        SolveBoardResult par = Solver.solveBoardParallel(in);

        StateAnalysis seqA = ((FreshTrickResult) seq).analysis();
        StateAnalysis parA = ((FreshTrickResult) par).analysis();
        assertEquals(3, seqA.declarerTricks());
        assertEquals(seqA.declarerTricks(), parA.declarerTricks());
        // Both should produce the same set of leader groups, each with the same declarerTricks.
        assertEquals(seqA.perLeaderChoice().size(), parA.perLeaderChoice().size());
        for (var entry : seqA.perLeaderChoice().entrySet()) {
            assertEquals(entry.getValue().declarerTricks(),
                    parA.perLeaderChoice().get(entry.getKey()).declarerTricks());
        }
    }

    @Test
    void parallel_partialTrick_falls_back_toSequential() {
        // Partial trick: parallelism applies only at trick-start.
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of());
        hands.put(EAST,  Set.of());
        hands.put(SOUTH, Set.of());
        hands.put(WEST,  Set.of(new Card(SPADES, FOUR)));
        SolverInput in = new SolverInput(hands, NoTrump.INSTANCE, WEST,
                List.of(new Card(SPADES, ACE), new Card(SPADES, TWO), new Card(SPADES, THREE)));

        SolveBoardResult seq = Solver.solveBoard(in);
        SolveBoardResult par = Solver.solveBoardParallel(in);
        assertTrue(par instanceof PartialTrickResult);
        assertEquals(((PartialTrickResult) seq).node().declarerTricks(),
                ((PartialTrickResult) par).node().declarerTricks());
    }

    private static SolverInput input(Player leader, com.example.dds.model.Trump trump,
                                     Set<Card> n, Set<Card> e, Set<Card> s, Set<Card> w) {
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, n);
        hands.put(EAST,  e);
        hands.put(SOUTH, s);
        hands.put(WEST,  w);
        return new SolverInput(hands, trump, leader, List.of());
    }

    private static void assertSameDeclarerTricks(SolverInput in) {
        SolveBoardResult seq = Solver.solveBoard(in);
        SolveBoardResult par = Solver.solveBoardParallel(in);
        int s = ((FreshTrickResult) seq).analysis().declarerTricks();
        int p = ((FreshTrickResult) par).analysis().declarerTricks();
        assertEquals(s, p);
    }
}
