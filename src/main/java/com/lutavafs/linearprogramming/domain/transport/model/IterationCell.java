package com.lutavafs.linearprogramming.domain.transport.model;

/**
 * Representa uma célula na iteração do método de transporte, contendo
 * informações sobre alocação, custo reduzido, marcação de circuito e status
 * básico.
 * 
 * @param allocation    alocação da célula.
 * @param reducedCost   custo reduzido da célula.
 * @param circuitMarker marcação de circuito da célula.
 * @param basic         status básico da célula.
 * @param entering      status de entrada da célula.
 * @param leaving       status de saída da célula.
 */
public record IterationCell(
                String allocation,
                String reducedCost,
                String circuitMarker,
                boolean basic,
                boolean entering,
                boolean leaving) {
}
