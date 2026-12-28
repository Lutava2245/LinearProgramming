package com.lutavafs.linearprogramming.domain.common.enums;

import com.lutavafs.linearprogramming.domain.simplex.model.SimplexProblem;
import com.lutavafs.linearprogramming.domain.transport.model.TransportationProblem;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Representa os tipos de otimização para problemas de programação linear como
 * {@link SimplexProblem} e {@link TransportationProblem}.
 * <p>
 * Os tipos de otimização são:
 * <ul>
 * <li>{@link #MAXIMIZATION}: Um problema de Maximização.</li>
 * <li>{@link #MINIMIZATION}: Um problema de Minimização.</li>
 * </ul>
 * <p>
 */
@RequiredArgsConstructor
@Getter
public enum OptimizationType {
    MAXIMIZATION("Maximização"),
    MINIMIZATION("Minimização");

    final String title;
}
