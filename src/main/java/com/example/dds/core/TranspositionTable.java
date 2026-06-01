package com.example.dds.core;

import com.example.dds.analysis.StateAnalysis;
import com.example.dds.model.State;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class TranspositionTable {

    private final Map<CanonicalKey, StateAnalysis> map = new HashMap<>();

    public Optional<StateAnalysis> get(State state) {
        return Optional.ofNullable(map.get(CanonicalKey.from(state)));
    }

    public void put(State state, StateAnalysis analysis) {
        map.put(CanonicalKey.from(state), analysis);
    }

    public int size() {
        return map.size();
    }
}
