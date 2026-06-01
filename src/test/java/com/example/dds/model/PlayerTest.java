package com.example.dds.model;

import org.junit.jupiter.api.Test;

import static com.example.dds.model.Player.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerTest {

    @Test
    void next_rotatesClockwise() {
        assertEquals(EAST, NORTH.next());
        assertEquals(SOUTH, EAST.next());
        assertEquals(WEST, SOUTH.next());
        assertEquals(NORTH, WEST.next());
    }

    @Test
    void side_partitionsNSvsEW() {
        assertEquals(Side.NS, NORTH.side());
        assertEquals(Side.NS, SOUTH.side());
        assertEquals(Side.EW, EAST.side());
        assertEquals(Side.EW, WEST.side());
    }

    @Test
    void ccwBy_walksCounterClockwise() {
        assertEquals(NORTH, NORTH.ccwBy(0));
        assertEquals(WEST, NORTH.ccwBy(1));
        assertEquals(SOUTH, NORTH.ccwBy(2));
        assertEquals(EAST, NORTH.ccwBy(3));
        assertEquals(NORTH, NORTH.ccwBy(4));
        assertEquals(NORTH, EAST.ccwBy(1));
    }
}
