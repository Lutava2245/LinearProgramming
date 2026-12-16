package com.lutavafs.linearprogramming.domain.transport.model;

public record IterationCell(
        String allocation,
        String reducedCost,
        String circuitMarker,
        boolean basic,
        boolean entering,
        boolean leaving
) {}
