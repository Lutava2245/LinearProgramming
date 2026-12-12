package com.lutavafs.linearprogramming.domain.simplex.model;

import com.lutavafs.linearprogramming.solver.impl.SimplexSolver;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Representa uma iteração do Tableau durante cálculo do simplex.
 *
 * @see SimplexSolver
 * @see SimplexTableau
 */
@AllArgsConstructor
@Data
public class SimplexIteration {
    /**
     * Título da Iteração. Pode ser {@code Inicial}, {@code Iteração N} ou
     * {@code Final}.
     */
    String title;

    /**
     * Índices da coluna pivô e linha pivô do Tableau, desconsiderando Z.
     */
    int[] pivot;

    /**
     * Nomes das linhas do Tableau.
     */
    String[] rowNames;

    /**
     * Nomes das colunas do Tableau.
     */
    String[] columnNames;

    /**
     * Matriz dos valores das variáveis do Tableau.
     */
    String[][] matrix;

    /**
     * Valor atual do Z
     */
    String currentZ;
}
