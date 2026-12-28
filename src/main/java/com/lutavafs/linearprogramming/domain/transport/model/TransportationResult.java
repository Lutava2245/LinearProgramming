package com.lutavafs.linearprogramming.domain.transport.model;

import java.util.List;

import com.lutavafs.linearprogramming.solver.impl.TransportationSolver;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Representa o resultado final de um problema de transporte.
 * 
 * @see TransportationSolver
 */
@AllArgsConstructor
@Data
public class TransportationResult {
    /**
     * Iterações do Tableau feitas durante o processo de transporte.
     */
    private List<TransportationIteration> iterations;

    /**
     * Rotas de transporte encontradas.
     */
    private List<TransportationRoute> routes;

    /**
     * Informações sobre o balanceamento do problema de transporte.
     */
    private BalanceInfo balanceInfo;

    /**
     * Cabeçalho do Tableau.
     */
    private TableauHeader header;

    /**
     * Status da solução.
     */
    private String status;

    /**
     * Tipo de otimização.
     */
    private String optimizationType;

    /**
     * Custo total da solução.
     */
    private String totalCost;

}
