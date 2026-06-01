package com.example.dds.analysis;

public sealed interface FollowerNode permits NextFollower, TrickComplete {

    int declarerTricks();
}
