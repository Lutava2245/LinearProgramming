package com.lutavafs.linearprogramming.util;

/**
 * Utilitário para formatação e cálculos com dados numéricos.
 */
public class MathHelper {
    /**
     * Valor de epsilon para comparação de números do tipo {@code double}.
     * <p>
     * O valor de epsilon é usado para determinar se dois números do tipo
     * {@code double} são considerados iguais, levando em conta a precisão limitada
     * dos números de ponto flutuante. Ele está definido como {@code 1e-9}, ou seja, dois
     * números são considerados iguais se a diferença entre eles for menor que
     * {@code 0.000000001}.
     * </p>
     * <p>
     * Epsilon é útil em cálculos numéricos, especialmente em algoritmos
     * que envolvem operações de ponto flutuante, onde pequenas diferenças podem
     * ocorrer devido à representação interna dos números.
     * </p>
     */
    public static final double EPSILON = 1e-9;

    private MathHelper() {}

    /**
     * Formata um número do tipo {@code double} para um {@code String} formatado.
     * <p>
     * {@code NaN} e valores infinitos são convertidos em texto. Caso
     * {@code |value| < epsilon}, será retornado {@code "0"}. Valores decimais são
     * converidos para frações ({@code 0.5 → "1/2"}, {@code 2.0 → "2"}, etc.)
     * </p>
     *
     * @param value valor numérico a ser formatado.
     * @return um {@code String} formatado.
     */
    public static String formatDouble(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value))
            return String.valueOf(value);

        if (Math.abs(value) < EPSILON) {
            return "0";
        }

        for (int d = 1; d <= 10000; d++) {
            long n = Math.round(value * d);

            if (Math.abs((double) n / d - value) < EPSILON) {
                final long GCD = greatestCommonDivisor(n, d);
                long simplifiedNum = n / GCD;
                long simplifiedDen = d / GCD;

                return simplifiedDen == 1 ? String.valueOf(simplifiedNum) : simplifiedNum + "/" + simplifiedDen;
            }
        }

        return String.valueOf(value);
    }

    /**
     * Calcula o Máximo Divisor Comum (MDC) de 2 valores numéricos.
     *
     * @param a primeiro valor numérico.
     * @param b segundo valor numérico.
     * @return valor absoluto de {@code a} se {@code b == 0}, caso contrário retorna
     *         a função recursiva com {@code b} e {@code a % b}.
     */
    private static long greatestCommonDivisor(long a, long b) {
        return b == 0 ? Math.abs(a) : greatestCommonDivisor(b, a % b);
    }
}
