package com.example.dds.core;

import com.example.dds.analysis.FollowerNode;
import com.example.dds.analysis.NextFollower;
import com.example.dds.analysis.StateAnalysis;
import com.example.dds.analysis.TrickComplete;
import com.example.dds.model.Card;
import com.example.dds.model.CardGroup;
import com.example.dds.model.Player;
import com.example.dds.model.Side;
import com.example.dds.model.State;
import com.example.dds.model.TrickOutcome;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Solver {

    private static final Logger LOG = Logger.getLogger(Solver.class.getName());
    private static final long PROGRESS_INTERVAL = Long.getLong("dds.progressInterval", 10_000L);

    private final Side declarerSide;
    private final TranspositionTable cache = new TranspositionTable();
    private long statesExplored = 0;
    private long cacheHits = 0;

    public Solver(Side declarerSide) {
        this.declarerSide = declarerSide;
    }

    public int cacheSize() {
        return cache.size();
    }

    public long statesExplored() {
        return statesExplored;
    }

    public long cacheHits() {
        return cacheHits;
    }

    public static SolveBoardResult solveBoard(SolverInput input) {
        Side declarerSide = input.leader().side();
        int m = input.currentTrick().size();
        Player trickLeader = input.leader().ccwBy(m);
        State state = new State(input.hands(), trickLeader, input.trump());
        Solver solver = new Solver(declarerSide);

        int handSize = input.hands().get(trickLeader).size();
        LOG.info(() -> "Solving: leader=" + input.leader()
                + " trump=" + input.trump()
                + " currentTrick=" + input.currentTrick().size() + " cards"
                + " handSize=" + handSize);

        long start = System.nanoTime();
        SolveBoardResult result = (m == 0)
                ? new FreshTrickResult(solver.solve(state))
                : new PartialTrickResult(solver.exploreFollower(state, input.currentTrick(), m));
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        int declarerTricks = switch (result) {
            case FreshTrickResult ftr -> ftr.analysis().declarerTricks();
            case PartialTrickResult ptr -> ptr.node().declarerTricks();
        };
        LOG.info(() -> "Solved: declarerTricks=" + declarerTricks
                + " states=" + solver.statesExplored
                + " cacheHits=" + solver.cacheHits
                + " cacheSize=" + solver.cache.size()
                + " time=" + elapsedMs + "ms");
        return result;
    }

    public StateAnalysis solve(State state) {
        if (state.tricksRemaining() == 0) {
            return StateAnalysis.terminal();
        }
        Optional<StateAnalysis> hit = cache.get(state);
        if (hit.isPresent()) {
            cacheHits++;
            return hit.get();
        }

        statesExplored++;
        if (LOG.isLoggable(Level.FINE) || statesExplored % PROGRESS_INTERVAL == 0) {
            long count = statesExplored;
            int tricksLeft = state.tricksRemaining();
            LOG.info(() -> "  progress: explored=" + count
                    + " cacheHits=" + cacheHits
                    + " tricksRemainingAtBranch=" + tricksLeft);
        }

        Player leader = state.leader();
        List<CardGroup> groups = TrickRules.legalGroupsFor(state, leader, List.of());

        LinkedHashMap<CardGroup, FollowerNode> perLeader = new LinkedHashMap<>();
        for (CardGroup g : groups) {
            List<Card> playedSoFar = List.of(g.representative());
            perLeader.put(g, exploreFollower(state, playedSoFar, 1));
        }

        int agg = aggregate(leader, perLeader.values());
        StateAnalysis result = new StateAnalysis(agg, leader, perLeader);
        cache.put(state, result);
        return result;
    }

    public FollowerNode exploreFollower(State state, List<Card> playedSoFar, int followerIdx) {
        if (followerIdx == 4) {
            Player trickLeader = state.leader();
            Player winner = TrickRules.winner(playedSoFar, trickLeader, state.trump());
            TrickOutcome outcome = new TrickOutcome(playedSoFar, trickLeader);
            State succ = TrickRules.successor(state, outcome);
            boolean declarerWon = winner.side() == declarerSide;
            StateAnalysis succAnalysis = solve(succ);
            int declarerTricks = succAnalysis.declarerTricks() + (declarerWon ? 1 : 0);
            return new TrickComplete(outcome, winner, declarerWon, succAnalysis, declarerTricks);
        }

        Player follower = state.leader();
        for (int i = 0; i < followerIdx; i++) {
            follower = follower.next();
        }

        List<CardGroup> legalGroups = TrickRules.legalGroupsFor(state, follower, playedSoFar);
        LinkedHashMap<CardGroup, FollowerNode> perFollower = new LinkedHashMap<>();
        for (CardGroup g : legalGroups) {
            List<Card> next = new ArrayList<>(playedSoFar);
            next.add(g.representative());
            perFollower.put(g, exploreFollower(state, List.copyOf(next), followerIdx + 1));
        }
        int agg = aggregate(follower, perFollower.values());
        return new NextFollower(follower, perFollower, agg);
    }

    private int aggregate(Player chooser, Collection<FollowerNode> children) {
        boolean isDeclarer = chooser.side() == declarerSide;
        int agg = isDeclarer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (FollowerNode c : children) {
            int v = c.declarerTricks();
            agg = isDeclarer ? Math.max(agg, v) : Math.min(agg, v);
        }
        return agg;
    }
}
