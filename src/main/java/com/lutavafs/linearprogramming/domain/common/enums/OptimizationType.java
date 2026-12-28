package com.lutavafs.linearprogramming.domain.common.enums;

import com.lutavafs.linearprogramming.domain.simplex.model.SimplexProblem;
import com.lutavafs.linearprogramming.domain.transport.model.TransportationProblem;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Representa os tipos de otimização para problemas de programação linear como
 * {@link SimplexProblem} e {@link TransportationProblem}.
 */
@RequiredArgsConstructor
@Getter
public enum OptimizationType {
    /**
     * Problema com objetivo de maximizar os ganhos.
     */
    MAXIMIZATION("Maximização"),
    /**
     * Problema com objetivo de minizar os custos.
     */
    MINIMIZATION("Minimização");

    private final String title;
}
