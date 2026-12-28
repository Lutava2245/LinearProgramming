package com.lutavafs.linearprogramming.util;

import java.util.Arrays;

/**
 * Utilitário para operações com arrays.
 */
public class ArrayHelper {
    private ArrayHelper() {}

    /**
     * Cria uma cópia profunda de um array bidimensional de {@code double}.
     * 
     * @param source array bidimensional de {@code double} a ser copiado.
     * @return uma nova matriz de {@code double} que é uma cópia profunda do array
     *         de origem.
     */
    public static double[][] deepCopy(double[][] source) {
        double[][] copy = new double[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = Arrays.copyOf(source[i], source[i].length);
        }
        return copy;
    }

    /**
     * Cria uma cópia profunda de um array bidimensional de {@code boolean}.
     * 
     * @param source array bidimensional de {@code boolean} a ser copiado.
     * @return uma nova matriz de {@code boolean} que é uma cópia profunda do array
     *         de origem.
     */
    public static boolean[][] deepCopy(boolean[][] source) {
        boolean[][] copy = new boolean[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = Arrays.copyOf(source[i], source[i].length);
        }
        return copy;
    }
}
