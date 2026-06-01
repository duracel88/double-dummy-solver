package com.example.dds.model;

public final class NoTrump implements Trump {

    public static final NoTrump INSTANCE = new NoTrump();

    private NoTrump() {}

    @Override
    public boolean equals(Object o) {
        return o instanceof NoTrump;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public String toString() {
        return "NT";
    }
}
