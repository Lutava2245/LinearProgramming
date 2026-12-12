package com.lutavafs.linearprogramming.domain.transport.model;

import com.lutavafs.linearprogramming.domain.common.enums.OptimizationType;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class TransportationProblem {
    public static final int MAX_DIMENSION = 12;

    @NotNull
    private OptimizationType optimizationType;

    @NotNull
    @Size(min = 2, max = MAX_DIMENSION)
    private double[][] costs;

    @NotNull
    @Size(min = 2, max = MAX_DIMENSION)
    private double[] origins;

    @NotNull
    @Size(min = 2, max = MAX_DIMENSION)
    private double[] destinations;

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
