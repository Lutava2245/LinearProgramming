package com.lutavafs.linearprogramming.domain.transport.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Representa o cabeçalho da tabela de transporte, incluindo rótulos de linhas e
 * colunas, custos unitários, suprimentos e demandas.
 */
@AllArgsConstructor
@Data
public class TableauHeader {

    /**
     * Rótulos das linhas da tabela de transporte, representando as origens.
     */
    private String[] rowLabels;

    /**
     * Rótulos das colunas da tabela de transporte, representando os destinos.
     */
    private String[] colLabels;

    /**
     * Matriz de custos unitários, onde cada elemento representa o custo de
     * transportar uma unidade de uma origem para um destino.
     */
    private String[][] unitCosts;

    /**
     * Suprimentos disponíveis em cada origem.
     */
    private String[] supplies;

    /**
     * Demandas necessárias em cada destino.
     */
    private String[] demands;

}
