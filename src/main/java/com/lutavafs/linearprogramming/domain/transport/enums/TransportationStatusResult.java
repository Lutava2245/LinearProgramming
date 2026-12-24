package com.lutavafs.linearprogramming.domain.transport.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Representa os resultados possíveis de uma solução de transporte atribuídos a
 * {@link TransportationStatusResult}.
 * <p>
 * Os resultados possíveis são:
 * <ul>
 * <li>{@link #OPTIMAL}: Quando a solução é única e ótima.</li>
 * <li>{@link #MULTIPLE_OPTIMAL}: Quando há várias soluções ótimas
 * possíveis.</li>
 * <li>{@link #DEGENERATE_CYCLING}: Quando o cálculo entra em loop e não
 * encontra uma solução.</li>
 * </ul>
 * </p>
 */
@Getter
@AllArgsConstructor
public enum TransportationStatusResult {
    OPTIMAL("Solução ótima"),
    MULTIPLE_OPTIMAL("Múltiplas Soluções"),
    DEGENERATE_CYCLING("Degeneração");

    final String title;
}
