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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Solver {

    private static final Logger LOG = Logger.getLogger(Solver.class.getName());
    private static final long PROGRESS_INTERVAL = Long.getLong("dds.progressInterval", 10_000L);

    private final Side declarerSide;
    private final TranspositionTable cache = new TranspositionTable();
    private final AtomicLong statesExplored = new AtomicLong(0);
    private final AtomicLong cacheHits = new AtomicLong(0);

    public Solver(Side declarerSide) {
        this.declarerSide = declarerSide;
    }

    public int cacheSize() {
        return cache.size();
    }

    public long statesExplored() {
        return statesExplored.get();
    }

    public long cacheHits() {
        return cacheHits.get();
    }

    public static SolveBoardResult solveBoard(SolverInput input) {
        return runBoard(input, false);
    }

    public static SolveBoardResult solveBoardParallel(SolverInput input) {
        return runBoard(input, true);
    }

    private static SolveBoardResult runBoard(SolverInput input, boolean parallel) {
        Side declarerSide = input.leader().side();
        int m = input.currentTrick().size();
        Player trickLeader = input.leader().ccwBy(m);
        State state = new State(input.hands(), trickLeader, input.trump());
        Solver solver = new Solver(declarerSide);

        int handSize = input.hands().get(trickLeader).size();
        LOG.info(() -> "Solving" + (parallel ? " [parallel]" : "")
                + ": leader=" + input.leader()
                + " trump=" + input.trump()
                + " currentTrick=" + input.currentTrick().size() + " cards"
                + " handSize=" + handSize);

        long start = System.nanoTime();
        SolveBoardResult result;
        if (m == 0) {
            StateAnalysis a = parallel ? solver.solveParallelRoot(state) : solver.solve(state);
            result = new FreshTrickResult(a);
        } else {
            // Partial-trick entry: parallel fan-out doesn't apply at mid-trick; run sequential.
            result = new PartialTrickResult(solver.exploreFollower(state, input.currentTrick(), m));
        }
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        int declarerTricks = switch (result) {
            case FreshTrickResult ftr -> ftr.analysis().declarerTricks();
            case PartialTrickResult ptr -> ptr.node().declarerTricks();
        };
        LOG.info(() -> "Solved: declarerTricks=" + declarerTricks
                + " states=" + solver.statesExplored.get()
                + " cacheHits=" + solver.cacheHits.get()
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
            cacheHits.incrementAndGet();
            return hit.get();
        }

        long n = statesExplored.incrementAndGet();
        if (LOG.isLoggable(Level.FINE) || n % PROGRESS_INTERVAL == 0) {
            int tricksLeft = state.tricksRemaining();
            LOG.info(() -> "  progress: explored=" + n
                    + " cacheHits=" + cacheHits.get()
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

    // Parallel variant: explore each leader card-group on a separate task.
    // Recursive calls inside the branches go through the regular sequential solve()
    // to avoid thread-explosion. The shared transposition table dedups overlap
    // between branches (the value of having ONE shared cache, not one per task).
    StateAnalysis solveParallelRoot(State state) {
        if (state.tricksRemaining() == 0) {
            return StateAnalysis.terminal();
        }
        Optional<StateAnalysis> hit = cache.get(state);
        if (hit.isPresent()) {
            cacheHits.incrementAndGet();
            return hit.get();
        }
        statesExplored.incrementAndGet();

        Player leader = state.leader();
        List<CardGroup> groups = TrickRules.legalGroupsFor(state, leader, List.of());

        // One task per group. Group-ordering preserved by stable-iteration LinkedHashMap fill.
        ConcurrentMap<CardGroup, FollowerNode> results = new ConcurrentHashMap<>();
        groups.parallelStream().forEach(g -> {
            List<Card> playedSoFar = List.of(g.representative());
            results.put(g, exploreFollower(state, playedSoFar, 1));
        });

        LinkedHashMap<CardGroup, FollowerNode> perLeader = new LinkedHashMap<>();
        for (CardGroup g : groups) {
            perLeader.put(g, results.get(g));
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
