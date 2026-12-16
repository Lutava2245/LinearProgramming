package com.lutavafs.linearprogramming.domain.transport.model;

import jakarta.validation.constraints.NotEmpty;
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
    @NotEmpty
    private IterationCell[][] grid;

    @NotNull
    String[] u;

    @NotNull
    String[] v;

    @NotNull
    String currentCost;

    @NotNull
    PivotStep pivotStep;

}