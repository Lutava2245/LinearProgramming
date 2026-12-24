package com.lutavafs.linearprogramming.exception;

import com.lutavafs.linearprogramming.domain.transport.enums.TransportationStatusResult;
import com.lutavafs.linearprogramming.domain.transport.model.BalanceInfo;
import com.lutavafs.linearprogramming.domain.transport.model.TableauHeader;
import com.lutavafs.linearprogramming.domain.transport.model.TransportationIteration;
import lombok.Getter;

import java.util.List;

/**
 * Exceção para erros de loop no problema de transporte em casos de degeneração.
 *
 * @see TransportationStatusResult#DEGENERATE_CYCLING
 */
@Getter
public class TransportationConvergenceException extends RuntimeException {
    /**
     * Iterações do Tableau feitas durante o processo do problema de transporte antes da exceção ser lançada.
     */
    private final List<TransportationIteration> iterations;

    /**
     * Informações de balanceamento do problema de transporte.
     */
    private final BalanceInfo balanceInfo;

    /**
     * Cabeçalho do Tableau usado no problema de transporte.
     */
    private final TableauHeader tableauHeader;

    /**
     * Construtor da exceção de convergência do problema de transporte.
     *
     * @param iterations Iterações do Tableau feitas durante o processo do problema de transporte antes da exceção ser lançada.
     */
    public TransportationConvergenceException(List<TransportationIteration> iterations, BalanceInfo balanceInfo, TableauHeader tableauHeader) {
        super("O algoritmo atingiu o limite de iterações sem convergir");
        this.iterations = iterations;
        this.balanceInfo = balanceInfo;
        this.tableauHeader = tableauHeader;
    }

}
