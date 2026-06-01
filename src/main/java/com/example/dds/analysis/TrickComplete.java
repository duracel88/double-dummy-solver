package com.example.dds.analysis;

import com.example.dds.model.Player;
import com.example.dds.model.TrickOutcome;

public record TrickComplete(TrickOutcome trick,
                            Player winner,
                            boolean declarerWonThisTrick,
                            StateAnalysis successor,
                            int declarerTricks) implements FollowerNode {}
