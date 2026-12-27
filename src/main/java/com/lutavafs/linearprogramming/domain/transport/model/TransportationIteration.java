package com.lutavafs.linearprogramming.domain.transport.model;

import com.lutavafs.linearprogramming.solver.impl.TransportationSolver;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Representa uma iteração do tableau durante o método de transporte.
 * <p>
 * Esta iteração é um snapshot do estado do processo de solução antes da
 * pivotagem. As variáveis básicas e as alocações após o pivô não estão
 * nesta iteração. Quando o problema é de maximização, os valores de
 * {@code u}, {@code v} e os custos reduzidos possuem sinal trocado.
 * </p>
 * 
 * @see TransportationSolver
 * @see TransportationTableau
 */
@AllArgsConstructor
@Data
public class TransportationIteration {

    /**
     * Título da iteração. Pode ser {@code Canto Noroeste}, {@code Iteração N} ou
     * {@code Final}.
     */
    @NotNull
    String title;

    /**
     * Matriz de células da iteração, onde cada célula contém informações sobre a
     * iteração atual.
     */
    @NotNull
    @NotEmpty
    private IterationCell[][] grid;

    /**
     * Vetor de valores u para a iteração atual.
     */
    String[] u;

    /**
     * Vetor de valores v para a iteração atual.
     */
    String[] v;

    /**
     * Valor do custo/lucro total da solução na iteração.
     */
    @NotNull
    String currentCost;

    /**
     * Passo de pivô associado à iteração, contendo informações sobre as células que
     * entraram e saíram da base, o valor de theta e os passos do circuito.
     */
    PivotStep pivotStep;

}