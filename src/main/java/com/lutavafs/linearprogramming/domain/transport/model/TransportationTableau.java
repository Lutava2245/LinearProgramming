package com.lutavafs.linearprogramming.domain.transport.model;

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
     * Vetor de suprimentos, onde cada elemento representa a quantidade disponível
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
     * Vetor de custos associados às origens.
     */
    private double[] u;

    /**
     * Vetor de custos associados aos destinos.
     */
    private double[] v;

    /**
     * Matriz de custos reduzidos.
     */
    private double[][] reducedCosts;

}
