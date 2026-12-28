package com.lutavafs.linearprogramming.domain.simplex.enums;

import com.lutavafs.linearprogramming.domain.simplex.model.SimplexResult;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Representa os resultados possíveis de um cálculo de Simplex atribuídos a
 * {@link SimplexResult}.
 */
@Getter
@AllArgsConstructor
public enum SimplexStatusResult {
    /**
     * Problema com solução única e ótima.
     */
    OPTIMAL("Solução ótima"),
    /**
     * Problema com várias soluções ótimas possíveis.
     */
    MULTIPLE_OPTIMAL("Múltiplas Soluções"),
    /**
     * Problema sem soluções possíveis.
     */
    INFEASIBLE("Inviável"),
    /**
     * Problema com solução ilimitada/infinita.
     */
    UNBOUNDED("Ilimitado"),
    /**
     * Problema que atingiu o limite de iterações e não encontra uma solução,
     * sugerindo ciclagem de degeneração.
     */
    DEGENERATE_CYCLING("Degeneração");

    final String title;
}
