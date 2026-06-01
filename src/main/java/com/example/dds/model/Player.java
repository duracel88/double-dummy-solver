package com.example.dds.model;

public enum Player {
    NORTH,
    EAST,
    SOUTH,
    WEST;

    public Player next() {
        Player[] vs = values();
        return vs[(ordinal() + 1) % vs.length];
    }

    public Side side() {
        return switch (this) {
            case NORTH, SOUTH -> Side.NS;
            case EAST, WEST -> Side.EW;
        };
    }

    public Player ccwBy(int n) {
        Player[] vs = values();
        int i = ((ordinal() - n) % vs.length + vs.length) % vs.length;
        return vs[i];
    }
}
