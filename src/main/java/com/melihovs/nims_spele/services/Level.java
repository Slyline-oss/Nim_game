package com.melihovs.nims_spele.services;

/**
 * Whose turn it is in a given position.
 * MAX = computer (wants grade +1), MIN = human (wants grade -1).
 */
public enum Level {
    MAX,
    MIN;

    public Level opponent() {
        return this == MAX ? MIN : MAX;
    }
}
