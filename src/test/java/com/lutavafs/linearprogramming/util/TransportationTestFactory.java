package com.lutavafs.linearprogramming.util;

import com.lutavafs.linearprogramming.domain.common.enums.OptimizationType;
import com.lutavafs.linearprogramming.domain.transport.enums.BalanceType;
import com.lutavafs.linearprogramming.domain.transport.enums.TransportationStatusResult;
import com.lutavafs.linearprogramming.domain.transport.model.*;
import com.lutavafs.linearprogramming.solver.impl.TransportationSolver;
import lombok.NonNull;

import java.util.List;

/**
 * Fábrica de testes para o {@link TransportationSolver}, fornecendo exemplos de
 * problemas e resultados esperados para diferentes cenários.
 */
public class TransportationTestFactory {

    /**
     * Célula básica comum.
     */
    public static IterationCell basic(String allocation) {
        return new IterationCell(allocation, "", "", true, false, false);
    }

    /**
     * Célula básica que faz parte do circuito.
     */
    public static IterationCell basic(String allocation, String marker) {
        return new IterationCell(allocation, "", marker, true, false, false);
    }

    /**
     * Célula básica do circuito que sai da base.
     */
    public static IterationCell leaving(String allocation, String marker) {
        return new IterationCell(allocation, "", marker, true, false, true);
    }

    /**
     * Célula não básica comum (exibe o custo reduzido, ou vazio se ainda não
     * calculado).
     */
    public static IterationCell nonBasic(String reducedCost) {
        return new IterationCell("", reducedCost, "", false, false, false);
    }

    /**
     * Célula não básica que entra na base.
     */
    public static IterationCell entering(String reducedCost) {
        return new IterationCell("", reducedCost, "+θ", false, true, false);
    }

    /**
     * Cria um problema de transporte de maximização balanceado para teste.
     * <p>
     * Oferta total = demanda total = 70. Os custos representam lucros unitários.
     *
     * @return problema de maximização balanceado.
     */
    public static @NonNull TransportationProblem getBalancedMaxExample() {
        TransportationProblem problem = new TransportationProblem();
        problem.setOptimizationType(OptimizationType.MAXIMIZATION);

        problem.setCosts(new double[][] {
                { 6.0, 8.0, 10.0 },
                { 8.0, 12.0, 13.0 }
        });
        problem.setOrigins(new double[] { 30.0, 40.0 });
        problem.setDestinations(new double[] { 20.0, 30.0, 20.0 });
        return problem;
    }

    /**
     * Cria o resultado esperado para o problema de maximização balanceado.
     *
     * @return resultado esperado do problema de maximização balanceado.
     */
    public static @NonNull TransportationResult getBalancedMaxExampleResult() {
        return new TransportationResult(
                List.of(
                        new TransportationIteration(
                                "Canto Noroeste",
                                new IterationCell[][] {
                                        { basic("20"), basic("10"), nonBasic("") },
                                        { nonBasic(""), basic("20"), basic("20") }
                                },
                                null,
                                null,
                                "700",
                                null),
                        new TransportationIteration(
                                "Iteração 1",
                                new IterationCell[][] {
                                        { basic("20"), leaving("10", "-θ"), entering("1") },
                                        { nonBasic("-2"), basic("20", "+θ"), basic("20", "-θ") }
                                },
                                new String[] { "0", "4" },
                                new String[] { "6", "8", "9" },
                                "700",
                                new PivotStep(
                                        new int[] { 0, 2 },
                                        new int[] { 0, 1 },
                                        "10",
                                        List.of(
                                                new CircuitStep(0, 2, 1),
                                                new CircuitStep(0, 1, -1),
                                                new CircuitStep(1, 1, 1),
                                                new CircuitStep(1, 2, -1)))),
                        new TransportationIteration(
                                "Final",
                                new IterationCell[][] {
                                        { basic("20"), nonBasic("-1"), basic("10") },
                                        { nonBasic("-1"), basic("30"), basic("10") }
                                },
                                new String[] { "0", "3" },
                                new String[] { "6", "9", "10" },
                                "710",
                                null)),
                List.of(
                        new TransportationRoute(0, 0, 20.0, 6.0, false),
                        new TransportationRoute(0, 2, 10.0, 10.0, false),
                        new TransportationRoute(1, 1, 30.0, 12.0, false),
                        new TransportationRoute(1, 2, 10.0, 13.0, false)),
                new BalanceInfo(BalanceType.BALANCED, "70", "70", "0"),
                new TableauHeader(
                        new String[] { "Origem 1", "Origem 2" },
                        new String[] { "Destino 1", "Destino 2", "Destino 3" },
                        new String[][] {
                                { "6", "8", "10" },
                                { "8", "12", "13" }
                        },
                        new String[] { "30", "40" },
                        new String[] { "20", "30", "20" }),
                TransportationStatusResult.OPTIMAL.getTitle(),
                OptimizationType.MAXIMIZATION.getTitle(),
                "710");
    }

    /**
     * Cria um problema de transporte de minimização balanceado para teste.
     * <p>
     * Oferta total = demanda total = 125.
     *
     * @return problema de minimização balanceado.
     */
    public static @NonNull TransportationProblem getBalancedMinExample() {
        TransportationProblem problem = new TransportationProblem();
        problem.setOptimizationType(OptimizationType.MINIMIZATION);

        problem.setCosts(new double[][] {
                { 8.0, 6.0, 10.0 },
                { 9.0, 12.0, 13.0 },
                { 14.0, 9.0, 16.0 }
        });
        problem.setOrigins(new double[] { 35.0, 50.0, 40.0 });
        problem.setDestinations(new double[] { 45.0, 20.0, 60.0 });
        return problem;
    }

    /**
     * Cria o resultado esperado para o problema de minimização balanceado.
     *
     * @return resultado esperado do problema de minimização balanceado.
     */
    public static @NonNull TransportationResult getBalancedMinExampleResult() {
        return new TransportationResult(
                List.of(
                        new TransportationIteration(
                                "Canto Noroeste",
                                new IterationCell[][] {
                                        { basic("35"), nonBasic(""), nonBasic("") },
                                        { basic("10"), basic("20"), basic("20") },
                                        { nonBasic(""), nonBasic(""), basic("40") }
                                },
                                null,
                                null,
                                "1510",
                                null),
                        new TransportationIteration(
                                "Iteração 1",
                                new IterationCell[][] {
                                        { basic("35"), nonBasic("-5"), nonBasic("-2") },
                                        { basic("10"), leaving("20", "-θ"), basic("20", "+θ") },
                                        { nonBasic("2"), entering("-6"), basic("40", "-θ") }
                                },
                                new String[] { "0", "1", "4" },
                                new String[] { "8", "11", "12" },
                                "1510",
                                new PivotStep(
                                        new int[] { 2, 1 },
                                        new int[] { 1, 1 },
                                        "20",
                                        List.of(
                                                new CircuitStep(2, 1, 1),
                                                new CircuitStep(2, 2, -1),
                                                new CircuitStep(1, 2, 1),
                                                new CircuitStep(1, 1, -1)))),
                        new TransportationIteration(
                                "Iteração 2",
                                new IterationCell[][] {
                                        { leaving("35", "-θ"), nonBasic("1"), entering("-2") },
                                        { basic("10", "+θ"), nonBasic("6"), basic("40", "-θ") },
                                        { nonBasic("2"), basic("20"), basic("20") }
                                },
                                new String[] { "0", "1", "4" },
                                new String[] { "8", "5", "12" },
                                "1390",
                                new PivotStep(
                                        new int[] { 0, 2 },
                                        new int[] { 0, 0 },
                                        "35",
                                        List.of(
                                                new CircuitStep(0, 2, 1),
                                                new CircuitStep(0, 0, -1),
                                                new CircuitStep(1, 0, 1),
                                                new CircuitStep(1, 2, -1)))),
                        new TransportationIteration(
                                "Final",
                                new IterationCell[][] {
                                        { nonBasic("2"), nonBasic("3"), basic("35") },
                                        { basic("45"), nonBasic("6"), basic("5") },
                                        { nonBasic("2"), basic("20"), basic("20") }
                                },
                                new String[] { "0", "3", "6" },
                                new String[] { "6", "3", "10" },
                                "1320",
                                null)),
                List.of(
                        new TransportationRoute(0, 2, 35.0, 10.0, false),
                        new TransportationRoute(1, 0, 45.0, 9.0, false),
                        new TransportationRoute(1, 2, 5.0, 13.0, false),
                        new TransportationRoute(2, 1, 20.0, 9.0, false),
                        new TransportationRoute(2, 2, 20.0, 16.0, false)),
                new BalanceInfo(BalanceType.BALANCED, "125", "125", "0"),
                new TableauHeader(
                        new String[] { "Origem 1", "Origem 2", "Origem 3" },
                        new String[] { "Destino 1", "Destino 2", "Destino 3" },
                        new String[][] {
                                { "8", "6", "10" },
                                { "9", "12", "13" },
                                { "14", "9", "16" }
                        },
                        new String[] { "35", "50", "40" },
                        new String[] { "45", "20", "60" }),
                TransportationStatusResult.OPTIMAL.getTitle(),
                OptimizationType.MINIMIZATION.getTitle(),
                "1320");
    }

    /**
     * Cria um problema de transporte de maximização com destino fictício para
     * teste.
     * <p>
     * Oferta total = 90 e demanda total = 70, então o balanceamento adiciona um
     * destino fictício com demanda 20. Os custos representam lucros unitários.
     *
     * @return problema de maximização com destino fictício.
     */
    public static @NonNull TransportationProblem getDummyDestinationMaxExample() {
        TransportationProblem problem = new TransportationProblem();
        problem.setOptimizationType(OptimizationType.MAXIMIZATION);

        problem.setCosts(new double[][] {
                { 10.0, 7.0 },
                { 8.0, 12.0 }
        });
        problem.setOrigins(new double[] { 50.0, 40.0 });
        problem.setDestinations(new double[] { 30.0, 40.0 });
        return problem;
    }

    /**
     * Cria o resultado esperado para o problema de maximização com destino
     * fictício.
     *
     * @return resultado esperado do problema de maximização com destino fictício.
     */
    public static @NonNull TransportationResult getDummyDestinationMaxExampleResult() {
        return new TransportationResult(
                List.of(
                        new TransportationIteration(
                                "Canto Noroeste",
                                new IterationCell[][] {
                                        { basic("30"), basic("20"), nonBasic("") },
                                        { nonBasic(""), basic("20"), basic("20") }
                                },
                                null,
                                null,
                                "680",
                                null),
                        new TransportationIteration(
                                "Iteração 1",
                                new IterationCell[][] {
                                        { basic("30"), leaving("20", "-θ"), entering("5") },
                                        { nonBasic("-7"), basic("20", "+θ"), basic("20", "-θ") }
                                },
                                new String[] { "0", "5" },
                                new String[] { "10", "7", "-5" },
                                "680",
                                new PivotStep(
                                        new int[] { 0, 2 },
                                        new int[] { 0, 1 },
                                        "20",
                                        List.of(
                                                new CircuitStep(0, 2, 1),
                                                new CircuitStep(0, 1, -1),
                                                new CircuitStep(1, 1, 1),
                                                new CircuitStep(1, 2, -1)))),
                        new TransportationIteration(
                                "Final",
                                new IterationCell[][] {
                                        { basic("30"), nonBasic("-5"), basic("20") },
                                        { nonBasic("-2"), basic("40"), basic("0") }
                                },
                                new String[] { "0", "0" },
                                new String[] { "10", "12", "0" },
                                "780",
                                null)),
                List.of(
                        new TransportationRoute(0, 0, 30.0, 10.0, false),
                        new TransportationRoute(0, 2, 20.0, 0.0, true),
                        new TransportationRoute(1, 1, 40.0, 12.0, false)),
                new BalanceInfo(BalanceType.DUMMY_DESTINATION, "90", "70", "20"),
                new TableauHeader(
                        new String[] { "Origem 1", "Origem 2" },
                        new String[] { "Destino 1", "Destino 2", "Destino Fictício" },
                        new String[][] {
                                { "10", "7", "0" },
                                { "8", "12", "0" }
                        },
                        new String[] { "50", "40" },
                        new String[] { "30", "40", "20" }),
                TransportationStatusResult.OPTIMAL.getTitle(),
                OptimizationType.MAXIMIZATION.getTitle(),
                "780");
    }

    /**
     * Cria um problema de transporte de minimização com origem fictícia para teste.
     * <p>
     * Oferta total = 200 e demanda total = 210, então o balanceamento adiciona uma
     * origem fictícia com oferta 10.
     * <p>
     * Exemplo da versão CLI original ({@code matriz-transporte.txt}).
     *
     * @return problema de minimização com origem fictícia.
     */
    public static @NonNull TransportationProblem getDummyOriginMinExample() {
        TransportationProblem problem = new TransportationProblem();
        problem.setOptimizationType(OptimizationType.MINIMIZATION);

        problem.setCosts(new double[][] {
                { 10.0, 15.0, 20.0 },
                { 12.0, 25.0, 18.0 },
                { 16.0, 14.0, 24.0 }
        });
        problem.setOrigins(new double[] { 100.0, 80.0, 20.0 });
        problem.setDestinations(new double[] { 100.0, 50.0, 60.0 });
        return problem;
    }

    /**
     * Cria o resultado esperado para o problema de minimização com origem fictícia.
     *
     * @return resultado esperado do problema de minimização com origem fictícia.
     */
    public static @NonNull TransportationResult getDummyOriginMinExampleResult() {
        return new TransportationResult(
                List.of(
                        new TransportationIteration(
                                "Canto Noroeste",
                                new IterationCell[][] {
                                        { basic("100"), basic("0"), nonBasic("") },
                                        { nonBasic(""), basic("50"), basic("30") },
                                        { nonBasic(""), nonBasic(""), basic("20") },
                                        { nonBasic(""), nonBasic(""), basic("10") }
                                },
                                null,
                                null,
                                "3270",
                                null),
                        new TransportationIteration(
                                "Iteração 1",
                                new IterationCell[][] {
                                        { basic("100"), basic("0"), nonBasic("12") },
                                        { nonBasic("-8"), basic("50", "-θ"), basic("30", "+θ") },
                                        { nonBasic("-10"), entering("-17"), leaving("20", "-θ") },
                                        { nonBasic("-2"), nonBasic("-7"), basic("10") }
                                },
                                new String[] { "0", "10", "16", "-8" },
                                new String[] { "10", "15", "8" },
                                "3270",
                                new PivotStep(
                                        new int[] { 2, 1 },
                                        new int[] { 2, 2 },
                                        "20",
                                        List.of(
                                                new CircuitStep(2, 1, 1),
                                                new CircuitStep(2, 2, -1),
                                                new CircuitStep(1, 2, 1),
                                                new CircuitStep(1, 1, -1)))),
                        new TransportationIteration(
                                "Iteração 2",
                                new IterationCell[][] {
                                        { basic("100", "-θ"), basic("0", "+θ"), nonBasic("12") },
                                        { entering("-8"), leaving("30", "-θ"), basic("50") },
                                        { nonBasic("7"), basic("20"), nonBasic("17") },
                                        { nonBasic("-2"), nonBasic("-7"), basic("10") }
                                },
                                new String[] { "0", "10", "-1", "-8" },
                                new String[] { "10", "15", "8" },
                                "2930",
                                new PivotStep(
                                        new int[] { 1, 0 },
                                        new int[] { 1, 1 },
                                        "30",
                                        List.of(
                                                new CircuitStep(1, 0, 1),
                                                new CircuitStep(1, 1, -1),
                                                new CircuitStep(0, 1, 1),
                                                new CircuitStep(0, 0, -1)))),
                        new TransportationIteration(
                                "Final",
                                new IterationCell[][] {
                                        { basic("70"), basic("30"), nonBasic("4") },
                                        { basic("30"), nonBasic("8"), basic("50") },
                                        { nonBasic("7"), basic("20"), nonBasic("9") },
                                        { nonBasic("6"), nonBasic("1"), basic("10") }
                                },
                                new String[] { "0", "2", "-1", "-16" },
                                new String[] { "10", "15", "16" },
                                "2690",
                                null)),
                List.of(
                        new TransportationRoute(0, 0, 70.0, 10.0, false),
                        new TransportationRoute(0, 1, 30.0, 15.0, false),
                        new TransportationRoute(1, 0, 30.0, 12.0, false),
                        new TransportationRoute(1, 2, 50.0, 18.0, false),
                        new TransportationRoute(2, 1, 20.0, 14.0, false),
                        new TransportationRoute(3, 2, 10.0, 0.0, true)),
                new BalanceInfo(BalanceType.DUMMY_ORIGIN, "200", "210", "10"),
                new TableauHeader(
                        new String[] { "Origem 1", "Origem 2", "Origem 3", "Origem Fictícia" },
                        new String[] { "Destino 1", "Destino 2", "Destino 3" },
                        new String[][] {
                                { "10", "15", "20" },
                                { "12", "25", "18" },
                                { "16", "14", "24" },
                                { "0", "0", "0" }
                        },
                        new String[] { "100", "80", "20", "10" },
                        new String[] { "100", "50", "60" }),
                TransportationStatusResult.OPTIMAL.getTitle(),
                OptimizationType.MINIMIZATION.getTitle(),
                "2690");
    }
}