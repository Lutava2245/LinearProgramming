package com.lutavafs.linearprogramming.domain.transport.model;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Data
public class TransportationTableau {

    private final double[][] costs;

    private final double[] supplies;

    private final double[] demands;

    private final double[][] allocations;

    private final boolean[][] isBasic;

    private final BalanceInfo balanceInfo;

    private double[] u;

    private double[] v;
    
    private double[][] reducedCosts;

}
