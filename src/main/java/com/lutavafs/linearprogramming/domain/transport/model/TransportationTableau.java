package com.lutavafs.linearprogramming.domain.transport.model;

import com.lutavafs.linearprogramming.domain.common.enums.OptimizationType;
import com.lutavafs.linearprogramming.solver.impl.TransportationSolver;
import lombok.Data;
import lombok.RequiredArgsConstructor;

/**
 * Representa a estrutura de matriz que organiza os dados do problema de
 * transporte.
 * <p>
 * As linhas representam as origens, as colunas representam os destinos, e cada
 * célula contém informações sobre custos, alocações e se a célula é básica ou
 * não. Além disso, a classe mantém informações sobre o balanceamento do
 * problema de transporte.
 * </p>
 * 
 * @see TransportationSolver
 */
@RequiredArgsConstructor
@Data
public class TransportationTableau {

    /**
     * Matriz de custos unitários, onde cada elemento representa o custo de
     * transportar uma unidade de uma origem para um destino.
     */
    private final double[][] costs;

    /**
     * Vetor de ofertas, onde cada elemento representa a quantidade disponível
     * em uma origem.
     */
    private final double[] supplies;

    /**
     * Vetor de demandas, onde cada elemento representa a quantidade solicitada
     * em um destino.
     */
    private final double[] demands;

    /**
     * Matriz de alocações, onde cada elemento representa a quantidade transportada
     * de uma origem para um destino.
     */
    private final double[][] allocations;

    /**
     * Matriz de informações sobre quais células são básicas.
     */
    private final boolean[][] isBasic;

    /**
     * Informações sobre o balanceamento do problema de transporte.
     */
    private final BalanceInfo balanceInfo;

    /**
     * Potenciais U das origens. Nas células básicas, u[i] + v[j] = custo.
     */
    private double[] u;

    /**
     * Potenciais V das origens. Nas células básicas, u[i] + v[j] = custo.
     */
    private double[] v;

    /**
     * Matriz de custos reduzidos. Quando
     * {@link OptimizationType#MAXIMIZATION}, seus sinais ficam trocados.
     */
    private double[][] reducedCosts;

}
