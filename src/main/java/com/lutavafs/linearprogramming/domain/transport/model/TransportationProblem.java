package com.lutavafs.linearprogramming.domain.transport.model;

import com.lutavafs.linearprogramming.domain.common.enums.OptimizationType;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa um problema de programação linear do tipo transporte.
 * <p>
 * Um problema de transporte é uma situação onde o objetivo é determinar a
 * quantidade de produtos a serem transportados de várias origens
 * {@code origins} para vários destinos {@code destinations}, minimizando o
 * custo ou maximizando o lucro, satisfazendo as restrições de oferta e demanda.
 * <p>
 * Caso o problema seja desbalanceado, o balanceamento é realizado durante a
 * criação do {@link TransportationTableau}.
 * </p>
 *
 * @see OptimizationType
 */
@NoArgsConstructor
@Data
public class TransportationProblem {

    /**
     * Tipo de otimização do problema.
     */
    @NotNull
    private OptimizationType optimizationType;

    /**
     * Matriz de custos do problema. Na maximização, eles representam o lucro.
     * Pode ter entre 2 a 12 origens e destinos.
     */
    @NotNull
    @Size(min = 2, max = 12)
    private double[][] costs;

    /**
     * Vetor de ofertas das origens. Pode ter entre 2 a 12 origens.
     */
    @NotNull
    @Size(min = 2, max = 12)
    private double[] origins;

    /**
     * Vetor de demandas dos destinos. Podem ter entre 2 a 12 destinos.
     */
    @NotNull
    @Size(min = 2, max = 12)
    private double[] destinations;

    /**
     * Valida se todas as ofertas e demandas são finitas e maiores que zero.
     * 
     * @return {@code true} se todas as ofertas e demandas forem válidas,
     *         {@code false} caso contrário.
     */
    @AssertTrue(message = "Todas as ofertas e demandas devem ser finitas e maiores que zero.")
    public boolean isSuppliesAndDemandsValid() {
        if (origins == null || destinations == null)
            return true;
        for (double s : origins) {
            if (!Double.isFinite(s) || s <= 0)
                return false;
        }
        for (double d : destinations) {
            if (!Double.isFinite(d) || d <= 0)
                return false;
        }
        return true;
    }

    /**
     * Valida se a matriz de custos tem dimensões consistentes com os vetores de
     * origens e destinos, e se todos os custos são números finitos.
     * 
     * @return {@code true} se a matriz de custos for válida, {@code false} caso
     *         contrário.
     */
    @AssertTrue(message = "A matriz de custos deve ter dimensões consistentes e apenas números finitos.")
    public boolean isCostsMatrixValid() {
        if (origins == null || destinations == null || costs == null)
            return true;
        if (costs.length != origins.length)
            return false;

        for (double[] row : costs) {
            if (row == null || row.length != destinations.length)
                return false;
            for (double c : row) {
                if (!Double.isFinite(c))
                    return false;
            }
        }
        return true;
    }

}
