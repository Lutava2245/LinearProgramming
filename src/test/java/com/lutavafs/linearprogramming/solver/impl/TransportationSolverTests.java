package com.lutavafs.linearprogramming.solver.impl;

import com.lutavafs.linearprogramming.domain.transport.enums.BalanceType;
import com.lutavafs.linearprogramming.domain.transport.model.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.lutavafs.linearprogramming.util.TransportationTestFactory.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;

public class TransportationSolverTests {

    private final TransportationSolver solver = new TransportationSolver();

    @Test
    public void createTableauTest() {
        TransportationProblem problem = getDummyOriginMinExample();
        TransportationTableau tableau = solver.createTableau(problem);
        BalanceInfo balanceInfo = tableau.getBalanceInfo();

        double[][] costs = new double[][] {
                { 10, 15, 20 },
                { 12, 25, 18 },
                { 16, 14, 24 },
                { 0, 0, 0 }
        };

        assertArrayEquals(costs, tableau.getCosts());
        assertEquals(BalanceType.DUMMY_ORIGIN, balanceInfo.getType());
        assertEquals("10", balanceInfo.getDummyAmount());
    }

    @Test
    public void northwestCornerTest() {
        TransportationProblem problem = getDummyOriginMinExample();
        TransportationTableau tableau = solver.createTableau(problem);
        solver.northwestCorner(tableau);

        double[][] allocations = new double[][] {
                { 100, 0, 0 },
                { 0, 50, 30 },
                { 0, 0, 20 },
                { 0, 0, 10 }
        };
        boolean[][] basics = new boolean[][] {
                { true, true, false },
                { false, true, true },
                { false, false, true },
                { false, false, true }
        };

        assertArrayEquals(allocations, tableau.getAllocations());
        assertArrayEquals(basics, tableau.getIsBasic());
    }

    @Test
    public void modifiedDistributionTest() {
        TransportationProblem problem = getDummyOriginMinExample();
        TransportationTableau tableau = solver.createTableau(problem);
        solver.northwestCorner(tableau);
        solver.modifiedDistribution(tableau);

        double[] u = new double[] { 0, 10, 16, -8 };
        double[] v = new double[] { 10, 15, 8 };

        assertArrayEquals(u, tableau.getU());
        assertArrayEquals(v, tableau.getV());
    }

    @Test
    public void calculateReducedCostsTest() {
        TransportationProblem problem = getDummyOriginMinExample();
        TransportationTableau tableau = solver.createTableau(problem);
        solver.northwestCorner(tableau);
        solver.modifiedDistribution(tableau);
        solver.calculateReducedCosts(tableau);

        double[][] expectedReducedCosts = new double[][] {
                { 0, 0, 12 },
                { -8, 0, 0 },
                { -10, -17, 0 },
                { -2, -7, 0 }
        };

        assertArrayEquals(expectedReducedCosts, tableau.getReducedCosts());
    }

    @Test
    public void findEnteringCellTest() {
        TransportationProblem problem = getDummyOriginMinExample();
        TransportationTableau tableau = solver.createTableau(problem);
        solver.northwestCorner(tableau);
        solver.modifiedDistribution(tableau);
        solver.calculateReducedCosts(tableau);
        int[] enteringCell = solver.findEnteringCell(tableau);

        int[] expectedEnteringCell = new int[] { 2, 1 };

        assertArrayEquals(expectedEnteringCell, enteringCell);
    }

    @Test
    public void findCircuitTest() {
        TransportationProblem problem = getDummyOriginMinExample();
        TransportationTableau tableau = solver.createTableau(problem);
        solver.northwestCorner(tableau);
        solver.modifiedDistribution(tableau);
        solver.calculateReducedCosts(tableau);
        int[] enteringCell = solver.findEnteringCell(tableau);
        List<CircuitStep> circuit = solver.findCircuit(tableau.getIsBasic(), enteringCell[0], enteringCell[1]);

        List<CircuitStep> expectedCircuit = List.of(
                new CircuitStep(2, 1, 1),
                new CircuitStep(2, 2, -1),
                new CircuitStep(1, 2, 1),
                new CircuitStep(1, 1, -1));

        assertIterableEquals(expectedCircuit, circuit);
    }

    @Test
    public void applyCircuitTest() {
        TransportationProblem problem = getDummyOriginMinExample();
        TransportationTableau tableau = solver.createTableau(problem);
        solver.northwestCorner(tableau);
        solver.modifiedDistribution(tableau);
        solver.calculateReducedCosts(tableau);
        int[] enteringCell = solver.findEnteringCell(tableau);
        List<CircuitStep> circuit = solver.findCircuit(tableau.getIsBasic(), enteringCell[0], enteringCell[1]);
        PivotStep step = solver.applyCircuit(tableau, circuit, enteringCell);

        PivotStep expectedStep = new PivotStep(
                new int[] { 2, 1 },
                new int[] { 2, 2 },
                "20",
                List.of(
                        new CircuitStep(2, 1, 1),
                        new CircuitStep(2, 2, -1),
                        new CircuitStep(1, 2, 1),
                        new CircuitStep(1, 1, -1)));
        double[][] allocations = new double[][] {
                { 100, 0, 0 },
                { 0, 30, 50 },
                { 0, 20, 0 },
                { 0, 0, 10 }
        };
        boolean[][] basics = new boolean[][] {
                { true, true, false },
                { false, true, true },
                { false, true, false },
                { false, false, true }
        };

        assertEquals(expectedStep, step);
        assertArrayEquals(allocations, tableau.getAllocations());
        assertArrayEquals(basics, tableau.getIsBasic());
    }

    @Test
    public void iterateTest() {
        TransportationProblem problem = getDummyOriginMinExample();
        List<TransportationIteration> iterations = new ArrayList<>();

        TransportationTableau tableau = solver.createTableau(problem);
        solver.northwestCorner(tableau);
        solver.iterate(problem, tableau, iterations);

        List<TransportationIteration> expectedIterations = List.of(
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
                                null));

        assertIterableEquals(expectedIterations, iterations);
    }
}
