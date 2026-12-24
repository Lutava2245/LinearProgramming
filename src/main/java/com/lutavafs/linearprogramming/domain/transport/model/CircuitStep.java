package com.lutavafs.linearprogramming.domain.transport.model;

/**
 * Representa um passo do circuito de uma iteração do método de transporte.
 * <p>
 * Um passo do circuito é definido por uma célula da tabela de transporte (linha
 * e coluna) e um sinal (+ ou -) que indica se a célula está sendo adicionada ou
 * removida do circuito.
 * </p>
 * 
 * @param row  índice da linha da célula no circuito
 * @param col  índice da coluna da célula no circuito
 * @param sign sinal que indica se a célula está sendo adicionada ou removida do
 *             circuito ({@code int} positivo para adição, {@code int} negativo
 *             para remoção)
 */
public record CircuitStep(int row, int col, int sign) {
    /**
     * Retorna uma representação formatada do passo do circuito.
     * <p>
     * A representação inclui os índices da linha e coluna (incrementados em 1 para
     * corresponder à notação humana) e o sinal associado ao passo do circuito.
     * </p>
     * 
     * @return uma string formatada representando o passo do circuito
     */
    public String formatted() {
        return String.format("(%d, %d) [%sθ]", row + 1, col + 1, sign > 0 ? "+" : "-");
    }
}
