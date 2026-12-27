package com.lutavafs.linearprogramming.domain.transport.model;

import com.lutavafs.linearprogramming.domain.transport.enums.BalanceType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Representa as informações de balanceamento em um problema de transporte.
 * <p>
 * Quando balanceado, {@code dummyAmount = 0}, e {@code totalSupply = totalDemand}.
 * Quando desbalanceado, tanto a oferta fictícia quanto a demanda fictícia não
 * possuem custo/lucro real.
 * </p>
 */
@AllArgsConstructor
@Data
public class BalanceInfo {

    /**
     * Tipo de balanceamento do problema de transporte.
     */
    @NotNull
    private BalanceType type;

    /**
     * Quantidade total de oferta no problema de transporte.
     */
    @NotNull
    private String totalSupply;

    /**
     * Quantidade total de demanda no problema de transporte.
     */
    @NotNull
    private String totalDemand;

    /**
     * Quantidade fictícia adicionada para balancear o problema de transporte.
     */
    @NotNull
    private String dummyAmount;

}
