package com.lutavafs.linearprogramming.exception;

import com.lutavafs.linearprogramming.domain.transport.enums.TransportationStatusResult;
import com.lutavafs.linearprogramming.domain.transport.model.BalanceInfo;
import com.lutavafs.linearprogramming.domain.transport.model.TableauHeader;
import com.lutavafs.linearprogramming.domain.transport.model.TransportationIteration;
import lombok.Getter;

import java.util.List;

/**
 * Exceção para erros de loop no algoritmo de transporte em casos de degeneração.
 *
 * @see TransportationStatusResult#DEGENERATE_CYCLING
 */
@Getter
public class TransportationConvergenceException extends RuntimeException {
    /**
     * Iterações do Tableau feitas durante o processo do algoritmo de transporte antes da exceção ser lançada.
     */
    private final List<TransportationIteration> iterations;

    private final BalanceInfo balanceInfo;

    private final TableauHeader tableauHeader;

    /**
     * Construtor da exceção de convergência do algoritmo de transporte.
     *
     * @param iterations Iterações do Tableau feitas durante o processo do algoritmo de transporte antes da exceção ser lançada.
     */
    public TransportationConvergenceException(List<TransportationIteration> iterations, BalanceInfo balanceInfo, TableauHeader tableauHeader) {
        super("O algoritmo atingiu o limite de iterações sem convergir");
        this.iterations = iterations;
        this.balanceInfo = balanceInfo;
        this.tableauHeader = tableauHeader;
    }

}
