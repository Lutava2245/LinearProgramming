package com.lutavafs.linearprogramming.exception;

import com.lutavafs.linearprogramming.domain.transport.enums.TransportationStatusResult;
import com.lutavafs.linearprogramming.domain.transport.model.BalanceInfo;
import com.lutavafs.linearprogramming.domain.transport.model.TableauHeader;
import com.lutavafs.linearprogramming.domain.transport.model.TransportationIteration;
import lombok.Getter;

import java.util.List;

/**
 * Exceção para problemas onde o limite de iterações foi atingido, possivelmente por
 * ciclagem.
 *
 * @see TransportationStatusResult#DEGENERATE_CYCLING
 */
@Getter
public class TransportationConvergenceException extends RuntimeException {
    /**
     * Iterações do Tableau feitas durante o processo do problema de transporte antes
     * da exceção ser lançada.
     */
    private final List<TransportationIteration> iterations;

    /**
     * Informações de balanceamento do problema de transporte.
     */
    private final BalanceInfo balanceInfo;

    /**
     * Cabeçalho do Tableau usado no problema de transporte.
     */
    private final TableauHeader header;

    /**
     * Construtor da exceção de convergência do problema de transporte.
     *
     * @param iterations iterações do Tableau feitas durante o processo do problema de transporte antes da exceção ser lançada.
     * @param balanceInfo informação de balanceamento do problema de transporte antes da exceção ser lançada.
     * @param header cabeçalho do Tableau do problema de transporte.
     */
    public TransportationConvergenceException(List<TransportationIteration> iterations, BalanceInfo balanceInfo, TableauHeader header) {
        super("O algoritmo atingiu o limite de iterações sem convergir");
        this.iterations = iterations;
        this.balanceInfo = balanceInfo;
        this.header = header;
    }

}
