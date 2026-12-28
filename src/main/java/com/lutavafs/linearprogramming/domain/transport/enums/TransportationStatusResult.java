package com.lutavafs.linearprogramming.domain.transport.enums;

import com.lutavafs.linearprogramming.domain.transport.model.TransportationResult;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Representa os resultados possíveis de uma solução de transporte atribuídos a
 * {@link TransportationResult}.
 */
@Getter
@AllArgsConstructor
public enum TransportationStatusResult {
    /**
     * Problema com solução única e ótima.
     */
    OPTIMAL("Solução ótima"),
    /**
     * Problema com várias soluções ótimas possíveis.
     */
    MULTIPLE_OPTIMAL("Múltiplas Soluções"),
    /**
     * Problema que atingiu o limite de iterações e não encontra uma solução,
     * sugerindo ciclagem de degeneração.
     */
    DEGENERATE_CYCLING("Degeneração");

    private final String title;
}
