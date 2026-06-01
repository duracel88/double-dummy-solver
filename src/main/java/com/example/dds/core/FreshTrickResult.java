package com.example.dds.core;

import com.example.dds.analysis.StateAnalysis;

public record FreshTrickResult(StateAnalysis analysis) implements SolveBoardResult {}
