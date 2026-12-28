package com.lutavafs.linearprogramming.domain.transport.model;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Representa um passo de pivô em uma iteração do método de transporte.
 * <p>
 * Um passo de pivô consiste em identificar as células que entraram e saíram da
 * base, o valor de theta (θ) e uma lista de passos do circuito.
 * <p>
 * Este passo representa um snapshot do estado do processo antes da pivotagem,
 * ou seja, a troca das células de alocação.
 * </p>
 */
@AllArgsConstructor
@Data
public class PivotStep {

    /**
     * Célula que entrou na base durante o passo.
     */
    @NotNull
    private int[] enteringCell;

    /**
     * Célula que saiu da base durante o passo.
     */
    @NotNull
    private int[] leavingCell;

    /**
     * Valor de theta que determina a quantidade a ser ajustada durante o passo.
     */
    @NotNull
    private String theta;

    /**
     * Lista de passos do circuito que descrevem o caminho percorrido na tabela de
     * transporte durante o passo do pivô.
     */
    @NotNull
    private List<CircuitStep> circuit;

}