package com.lutavafs.linearprogramming.domain.transport.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Representa o cabeçalho de {@link TransportationTableau}, incluindo rótulos de linhas e
 * colunas, custos unitários, ofertas e demandas.
 */
@AllArgsConstructor
@Data
public class TableauHeader {

    /**
     * Rótulos das linhas do tableau, representando as origens.
     */
    private String[] rowLabels;

    /**
     * Rótulos das colunas do tableau, representando os destinos.
     */
    private String[] colLabels;

    /**
     * Matriz de custos unitários, onde cada elemento representa o custo de
     * transportar uma unidade de uma origem para um destino.
     */
    private String[][] unitCosts;

    /**
     * Ofertas disponíveis em cada origem.
     */
    private String[] supplies;

    /**
     * Demandas necessárias em cada destino.
     */
    private String[] demands;

}
