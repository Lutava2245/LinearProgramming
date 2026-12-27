package com.lutavafs.linearprogramming.domain.transport.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Representa uma rota de transporte, incluindo origem, destino, quantidade
 * transportada, custo unitário e se é uma rota fictícia.
 * <p>
 * Uma rota de transporte é definida por um índice de origem
 * {@code originIndex}, um índice de destino {@code destinationIndex}, a
 * quantidade de unidades transportadas {@code quantity}, o custo unitário
 * associado à rota {@code unitCost} e indica se a rota envolve origem ou
 * destino fictício {@code isDummy}.
 * </p>
 */
@AllArgsConstructor
@Data
public class TransportationRoute {

    /**
     * Índice da origem da rota de transporte.
     */
    private int originIndex;

    /**
     * Índice do destino da rota de transporte.
     */
    private int destinationIndex;

    /**
     * Quantidade de unidades transportadas pela rota.
     */
    private double quantity;

    /**
     * Custo unitário associado à rota.
     */
    private double unitCost;

    /**
     * Indicador de se a rota é fictícia (dummy).
     */
    private boolean isDummy;

    /**
     * Calcula o custo subtotal da rota de transporte, multiplicando a quantidade
     * transportada pelo custo unitário.
     * 
     * @return custo subtotal da rota de transporte.
     */
    public double subtotalCost() {
        return quantity * unitCost;
    }
}
