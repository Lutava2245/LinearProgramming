package com.lutavafs.linearprogramming.domain.transport.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * TransportationIteration
 */
@AllArgsConstructor
@Data
public class TransportationIteration {

    @NotNull
    String title;

    @NotNull
    String[][] allocations;

    @NotNull
    String[] u;

    @NotNull
    String[] v;

    @NotNull
    String[][] reducedCosts;

    @NotNull
    String[][] circuitMarkers;

    @NotNull
    String currentCost;

    @NotNull
    PivotStep pivotStep;

}