package com.example.dds.core;

import com.example.dds.analysis.FollowerNode;
import com.example.dds.analysis.NextFollower;
import com.example.dds.analysis.StateAnalysis;
import com.example.dds.analysis.TrickComplete;
import com.example.dds.model.Card;
import com.example.dds.model.NoTrump;
import com.example.dds.model.Player;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.example.dds.model.Player.*;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.SPADES;
import static org.junit.jupiter.api.Assertions.*;

class SolverBoardTest {

    @Test
    void emptyCurrentTrick_returnsFreshTrickResult() {
        SolverInput input = new SolverInput(handsFromCards(
                new Card(SPADES, ACE), new Card(SPADES, TWO),
                new Card(SPADES, THREE), new Card(SPADES, FOUR)),
                NoTrump.INSTANCE, NORTH, List.of());

        SolveBoardResult r = Solver.solveBoard(input);

        assertTrue(r instanceof FreshTrickResult);
        StateAnalysis a = ((FreshTrickResult) r).analysis();
        assertEquals(1, a.declarerTricks());
    }

    @Test
    void threeCardsPlayed_returnsPartialTrickResultForLastPlayer() {
        // N led, E played, S played; W to play. m = 3.
        // Per BRIDGE_RULES_SOLVER.md §5: players who already played hold one fewer card.
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of());
        hands.put(EAST,  Set.of());
        hands.put(SOUTH, Set.of());
        hands.put(WEST,  Set.of(new Card(SPADES, FOUR)));

        List<Card> currentTrick = List.of(
                new Card(SPADES, ACE), new Card(SPADES, TWO), new Card(SPADES, THREE));
        SolverInput input = new SolverInput(hands, NoTrump.INSTANCE, WEST, currentTrick);

        SolveBoardResult r = Solver.solveBoard(input);

        assertTrue(r instanceof PartialTrickResult, "expected partial-trick result for m=3");
        FollowerNode node = ((PartialTrickResult) r).node();
        // W has 1 legal move (S4); recurses to TrickComplete via NextFollower's single child.
        assertTrue(node instanceof NextFollower);
        NextFollower nf = (NextFollower) node;
        assertEquals(WEST, nf.follower());
        assertEquals(1, nf.perFollowerChoice().size());

        FollowerNode child = nf.perFollowerChoice().values().iterator().next();
        assertTrue(child instanceof TrickComplete);
        TrickComplete tc = (TrickComplete) child;
        assertEquals(NORTH, tc.winner()); // SA highest
    }

    @Test
    void freshTrick_equivalentToDirectSolve() {
        SolverInput input = new SolverInput(handsFromCards(
                new Card(SPADES, ACE), new Card(SPADES, TWO),
                new Card(SPADES, THREE), new Card(SPADES, FOUR)),
                NoTrump.INSTANCE, NORTH, List.of());

        SolveBoardResult r1 = Solver.solveBoard(input);
        StateAnalysis viaDriver = ((FreshTrickResult) r1).analysis();

        StateAnalysis direct = new Solver(NORTH.side()).solve(
                new com.example.dds.model.State(
                        input.hands(), NORTH, NoTrump.INSTANCE));

        assertEquals(direct.declarerTricks(), viaDriver.declarerTricks());
    }

    private static Map<Player, Set<Card>> handsFromCards(Card n, Card e, Card s, Card w) {
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(n));
        hands.put(EAST,  Set.of(e));
        hands.put(SOUTH, Set.of(s));
        hands.put(WEST,  Set.of(w));
        return hands;
    }
}
