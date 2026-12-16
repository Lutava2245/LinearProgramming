package com.lutavafs.linearprogramming.solver.impl;

import com.lutavafs.linearprogramming.domain.common.enums.OptimizationType;
import com.lutavafs.linearprogramming.domain.transport.enums.BalanceType;
import com.lutavafs.linearprogramming.domain.transport.enums.TransportationStatusResult;
import com.lutavafs.linearprogramming.domain.transport.model.*;
import com.lutavafs.linearprogramming.exception.TransportationConvergenceException;
import com.lutavafs.linearprogramming.solver.Solver;
import com.lutavafs.linearprogramming.util.ArrayHelper;
import com.lutavafs.linearprogramming.util.MathHelper;

import java.util.*;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

@Service
public class TransportationSolver implements Solver<TransportationProblem, TransportationResult> {
    private static final int MAX_ITERATIONS = 1000;

    @Override
    public TransportationResult calculate(TransportationProblem problem) {
        List<TransportationIteration> iterations = new ArrayList<>();
        TransportationTableau tableau = createTableau(problem);

        northwestCorner(tableau);
        iterations.add(getIteration(
                problem,
                "Canto Noroeste",
                tableau.getAllocations(),
                tableau.getIsBasic(),
                null,
                null,
                null,
                null));

        TransportationStatusResult status = iterate(problem, tableau, iterations);
        return getResult(problem, tableau, status, iterations);
    }

    protected TransportationTableau createTableau(TransportationProblem problem) {
        int origins = problem.getOrigins().length;
        int destinations = problem.getDestinations().length;
        int balancedCols = destinations;
        int balancedRows = origins;

        BalanceType balanceType = BalanceType.BALANCED;
        double totalSupply = Arrays.stream(problem.getOrigins()).sum();
        double totalDemand = Arrays.stream(problem.getDestinations()).sum();
        double dummyAmount = totalSupply - totalDemand;

        if (dummyAmount > MathHelper.EPSILON) {
            balancedCols += 1;
            balanceType = BalanceType.DUMMY_DESTINATION;
        } else if (dummyAmount < -MathHelper.EPSILON) {
            balancedRows += 1;
            balanceType = BalanceType.DUMMY_ORIGIN;
        }

        double[][] balancedCosts = new double[balancedRows][balancedCols];
        int sign = problem.getOptimizationType() == OptimizationType.MAXIMIZATION ? -1 : 1;
        for (int i = 0; i < origins; i++) {
            for (int j = 0; j < destinations; j++) {
                balancedCosts[i][j] = sign * problem.getCosts()[i][j];
            }
        }
        double finalDummy = balanceType == BalanceType.BALANCED ? 0.0 : Math.abs(dummyAmount);
        double[][] allocations = new double[balancedRows][balancedCols];
        boolean[][] isBasic = new boolean[balancedRows][balancedCols];
        BalanceInfo balanceInfo = new BalanceInfo(balanceType, MathHelper.formatDouble(totalSupply),
                MathHelper.formatDouble(totalDemand), MathHelper.formatDouble(finalDummy));

        double[] supplies = Arrays.copyOf(problem.getOrigins(), balancedRows);
        double[] demands = Arrays.copyOf(problem.getDestinations(), balancedCols);
        switch (balanceType) {
            case DUMMY_DESTINATION:
                demands[balancedCols - 1] = finalDummy;
                break;

            case DUMMY_ORIGIN:
                supplies[balancedRows - 1] = finalDummy;
                break;

            default:
                break;
        }

        return new TransportationTableau(balancedCosts, supplies, demands, allocations, isBasic, balanceInfo);
    }

    protected void northwestCorner(TransportationTableau tableau) {
        double[] supplies = Arrays.copyOf(tableau.getSupplies(), tableau.getSupplies().length);
        double[] demands = Arrays.copyOf(tableau.getDemands(), tableau.getDemands().length);
        double[][] allocations = tableau.getAllocations();
        boolean[][] isBasic = tableau.getIsBasic();

        int i = 0;
        int j = 0;

        while (i < supplies.length && j < demands.length) {
            double quantity = Math.min(supplies[i], demands[j]);

            allocations[i][j] = quantity;
            isBasic[i][j] = true;

            supplies[i] -= quantity;
            demands[j] -= quantity;

            boolean supplyExhausted = supplies[i] <= MathHelper.EPSILON;
            boolean demandExhausted = demands[j] <= MathHelper.EPSILON;

            if (supplyExhausted && demandExhausted) {
                if (j + 1 < demands.length) {
                    j++;
                } else {
                    i++;
                }
            } else if (supplyExhausted) {
                i++;
            } else {
                j++;
            }
        }
    }

    protected TransportationStatusResult iterate(TransportationProblem problem, TransportationTableau tableau,
            List<TransportationIteration> iterations) {
        int currentIteration = 0;

        while (currentIteration < MAX_ITERATIONS) {
            modifiedDistribution(tableau);
            calculateReducedCosts(tableau);
            int[] enteringCell = findEnteringCell(tableau);

            if (enteringCell == null) {
                TransportationStatusResult status = getStatusResult(tableau);

                iterations.add(getIteration(
                        problem,
                        "Final",
                        tableau.getAllocations(),
                        tableau.getIsBasic(),
                        tableau.getU(),
                        tableau.getV(),
                        tableau.getReducedCosts(),
                        null));
                return status;
            }
            double[][] prevAllocations = ArrayHelper.deepCopy(tableau.getAllocations());
            boolean[][] prevIsBasic = ArrayHelper.deepCopy(tableau.getIsBasic());

            List<CircuitStep> circuit = findCircuit(tableau.getIsBasic(), enteringCell[0], enteringCell[1]);
            PivotStep step = applyCircuit(tableau, circuit, enteringCell);

            currentIteration++;
            iterations.add(getIteration(
                    problem,
                    "Iteração " + currentIteration,
                    prevAllocations,
                    prevIsBasic,
                    tableau.getU(),
                    tableau.getV(),
                    tableau.getReducedCosts(),
                    step));
        }
        throw new TransportationConvergenceException(iterations, tableau.getBalanceInfo(), buildTableauHeader(problem, tableau));

    }

    private static @NonNull TransportationStatusResult getStatusResult(TransportationTableau tableau) {
        for (int i = 0; i < tableau.getReducedCosts().length; i++) {
            for (int j = 0; j < tableau.getReducedCosts()[i].length; j++) {
                if (!tableau.getIsBasic()[i][j] && Math.abs(tableau.getReducedCosts()[i][j]) <= MathHelper.EPSILON) {
                    return TransportationStatusResult.MULTIPLE_OPTIMAL;
                }
            }
        }
        return TransportationStatusResult.OPTIMAL;
    }

    private record Node(boolean isOrigin, int index) {
    }

    protected void modifiedDistribution(TransportationTableau tableau) {
        double[][] costs = tableau.getCosts();
        boolean[][] isBasic = tableau.getIsBasic();
        int origins = costs.length;
        int destinations = costs[0].length;

        double[] u = new double[origins];
        double[] v = new double[destinations];
        Arrays.fill(u, Double.NaN);
        Arrays.fill(v, Double.NaN);

        Queue<Node> queue = new ArrayDeque<>();

        u[0] = 0.0;
        queue.add(new Node(true, 0));

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            if (current.isOrigin()) {
                int i = current.index();
                for (int j = 0; j < destinations; j++) {
                    if (isBasic[i][j] && Double.isNaN(v[j])) {
                        v[j] = costs[i][j] - u[i];
                        queue.add(new Node(false, j));
                    }
                }
            } else {
                int j = current.index();
                for (int i = 0; i < origins; i++) {
                    if (isBasic[i][j] && Double.isNaN(u[i])) {
                        u[i] = costs[i][j] - v[j];
                        queue.add(new Node(true, i));
                    }
                }
            }
        }

        for (double val : u) {
            if (Double.isNaN(val)) {
                throw new IllegalStateException("Base inválida: nem todas as origens estão conectadas.");
            }
        }
        for (double val : v) {
            if (Double.isNaN(val)) {
                throw new IllegalStateException("Base inválida: nem todos os destinos estão conectados.");
            }
        }

        tableau.setU(u);
        tableau.setV(v);
    }

    protected void calculateReducedCosts(TransportationTableau tableau) {
        double[][] costs = tableau.getCosts();
        boolean[][] isBasic = tableau.getIsBasic();
        double[] u = tableau.getU();
        double[] v = tableau.getV();

        int origins = costs.length;
        int destinations = costs[0].length;
        double[][] reducedCosts = new double[origins][destinations];

        for (int i = 0; i < origins; i++) {
            for (int j = 0; j < destinations; j++) {
                if (!isBasic[i][j]) {
                    reducedCosts[i][j] = costs[i][j] - u[i] - v[j];
                }
            }
        }

        tableau.setReducedCosts(reducedCosts);
    }

    protected int[] findEnteringCell(TransportationTableau tableau) {
        double minVal = -MathHelper.EPSILON;
        int[] enteringCell = null;

        for (int i = 0; i < tableau.getReducedCosts().length; i++) {
            for (int j = 0; j < tableau.getReducedCosts()[i].length; j++) {
                if (!tableau.getIsBasic()[i][j] && tableau.getReducedCosts()[i][j] < minVal) {
                    minVal = tableau.getReducedCosts()[i][j];
                    enteringCell = new int[] { i, j };
                }
            }
        }

        return enteringCell;
    }

    protected List<CircuitStep> findCircuit(boolean[][] isBasic, int enterRow, int enterCol) {
        int m = isBasic.length;
        int n = isBasic[0].length;

        Node start = new Node(true, enterRow);
        Node target = new Node(false, enterCol);

        Queue<Node> queue = new ArrayDeque<>();
        Map<Node, Node> parent = new HashMap<>();

        queue.add(start);
        parent.put(start, null);

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            if (current.equals(target)) {
                break;
            }

            if (current.isOrigin()) {
                int i = current.index();
                for (int j = 0; j < n; j++) {
                    if (isBasic[i][j]) {
                        Node next = new Node(false, j);
                        if (!parent.containsKey(next)) {
                            parent.put(next, current);
                            queue.add(next);
                        }
                    }
                }
            } else {
                int j = current.index();
                for (int i = 0; i < m; i++) {
                    if (isBasic[i][j]) {
                        Node next = new Node(true, i);
                        if (!parent.containsKey(next)) {
                            parent.put(next, current);
                            queue.add(next);
                        }
                    }
                }
            }
        }

        if (!parent.containsKey(target)) {
            throw new IllegalStateException("Não foi possível fechar um circuito válido a partir da célula (" + enterRow
                    + ", " + enterCol + ").");
        }

        List<Node> nodePath = new ArrayList<>();
        for (Node step = target; step != null; step = parent.get(step)) {
            nodePath.add(step);
        }
        Collections.reverse(nodePath);

        List<CircuitStep> circuit = new ArrayList<>();
        circuit.add(new CircuitStep(enterRow, enterCol, +1));

        for (int k = 0; k < nodePath.size() - 1; k++) {
            Node a = nodePath.get(k);
            Node b = nodePath.get(k + 1);

            int r = a.isOrigin() ? a.index() : b.index();
            int c = a.isOrigin() ? b.index() : a.index();
            int sign = (circuit.size() % 2 == 0) ? +1 : -1;

            circuit.add(new CircuitStep(r, c, sign));
        }

        return circuit;
    }

    protected PivotStep applyCircuit(TransportationTableau tableau, List<CircuitStep> circuit, int[] enteringCell) {
        double[][] allocations = tableau.getAllocations();
        boolean[][] isBasic = tableau.getIsBasic();

        double theta = Double.POSITIVE_INFINITY;
        for (CircuitStep step : circuit) {
            if (step.sign() == -1 && allocations[step.row()][step.col()] < theta) {
                theta = allocations[step.row()][step.col()];
            }
        }

        for (CircuitStep step : circuit) {
            allocations[step.row()][step.col()] += step.sign() * theta;
        }

        CircuitStep entering = circuit.getFirst();
        isBasic[entering.row()][entering.col()] = true;

        int[] leavingCell = null;
        for (CircuitStep step : circuit) {
            if (step.sign() == -1 && allocations[step.row()][step.col()] <= MathHelper.EPSILON) {
                allocations[step.row()][step.col()] = 0.0;
                if (leavingCell == null
                        || step.row() < leavingCell[0]
                        || (step.row() == leavingCell[0] && step.col() < leavingCell[1])) {
                    leavingCell = new int[] { step.row(), step.col() };
                }
            }
        }

        if (leavingCell != null) {
            isBasic[leavingCell[0]][leavingCell[1]] = false;
        }

        return new PivotStep(enteringCell, leavingCell, MathHelper.formatDouble(theta), circuit);
    }

    private TransportationIteration getIteration(TransportationProblem problem, String title, double[][] allocations,
            boolean[][] isBasic, double[] u, double[] v, double[][] reducedCosts, PivotStep step) {
        int sign = (problem.getOptimizationType() == OptimizationType.MAXIMIZATION) ? -1 : 1;
        int rows = allocations.length;
        int cols = allocations[0].length;

        String[] uString = null;
        String[] vString = null;
        double[][] signedReducedCosts = null;

        double currentCost = 0.0;
        for (int i = 0; i < problem.getCosts().length; i++) {
            for (int j = 0; j < problem.getCosts()[i].length; j++) {
                if (allocations[i][j] > MathHelper.EPSILON) {
                    currentCost += allocations[i][j] * problem.getCosts()[i][j];
                }
            }
        }

        if (u != null && v != null && reducedCosts != null) {
            uString = new String[u.length];
            vString = new String[v.length];
            signedReducedCosts = new double[rows][cols];

            for (int i = 0; i < uString.length; i++) {
                uString[i] = MathHelper.formatDouble(u[i] * sign);
            }

            for (int i = 0; i < vString.length; i++) {
                vString[i] = MathHelper.formatDouble(v[i] * sign);
            }

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    signedReducedCosts[i][j] = reducedCosts[i][j] * sign;
                }
            }
        }

        String[][] circuitMarkers = new String[rows][cols];
        for (int i = 0; i < rows; i++) {
            Arrays.fill(circuitMarkers[i], "");
        }

        int[] enteringCell = new int[] { -1, -1 };
        int[] leavingCell = new int[] { -1, -1 };

        if (step != null) {
            if (step.getEnteringCell() != null) {
                enteringCell = step.getEnteringCell();
            }
            if (step.getLeavingCell() != null) {
                leavingCell = step.getLeavingCell();
            }
            if (step.getCircuit() != null) {
                for (CircuitStep cs : step.getCircuit()) {
                    circuitMarkers[cs.row()][cs.col()] = cs.sign() > 0 ? "+θ" : "-θ";
                }
            }
        }

        IterationCell[][] grid = new IterationCell[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                boolean basic = isBasic[i][j];
                String allocStr = basic ? MathHelper.formatDouble(allocations[i][j]) : "";
                String reducedStr = (!basic && signedReducedCosts != null)
                        ? MathHelper.formatDouble(signedReducedCosts[i][j])
                        : "";
                boolean entering = (i == enteringCell[0] && j == enteringCell[1]);
                boolean leaving = (i == leavingCell[0] && j == leavingCell[1]);

                grid[i][j] = new IterationCell(
                        allocStr,
                        reducedStr,
                        circuitMarkers[i][j],
                        basic,
                        entering,
                        leaving);
            }
        }

        return new TransportationIteration(
                title,
                grid,
                uString,
                vString,
                MathHelper.formatDouble(currentCost),
                step);
    }

    private TransportationResult getResult(TransportationProblem problem, TransportationTableau tableau,
            TransportationStatusResult status, List<TransportationIteration> iterations) {
        int rows = tableau.getAllocations().length;
        int cols = tableau.getAllocations()[0].length;

        List<TransportationRoute> routes = new ArrayList<>();
        double totalCost = 0.0;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                double qty = tableau.getAllocations()[i][j];
                if (qty > MathHelper.EPSILON) {
                    boolean isDummy = (i >= problem.getOrigins().length || j >= problem.getDestinations().length);
                    double unitCost = isDummy ? 0.0 : problem.getCosts()[i][j];

                    TransportationRoute route = new TransportationRoute(i, j, qty, unitCost, isDummy);
                    routes.add(route);

                    if (!isDummy) {
                        totalCost += route.subtotalCost();
                    }
                }
            }
        }

        TableauHeader header = buildTableauHeader(problem, tableau);

        return new TransportationResult(
                iterations,
                routes,
                tableau.getBalanceInfo(),
                header,
                status.getTitle(),
                problem.getOptimizationType().getTitle(),
                MathHelper.formatDouble(totalCost));
    }

    private TableauHeader buildTableauHeader(TransportationProblem problem, TransportationTableau tableau) {
        int totalRows = tableau.getAllocations().length;
        int totalCols = tableau.getAllocations()[0].length;
        int origins = problem.getOrigins().length;
        int destinations = problem.getDestinations().length;

        String[] rowLabels = new String[totalRows];
        for (int i = 0; i < totalRows; i++) {
            rowLabels[i] = (i < origins) ? "Origem " + (i + 1) : "Origem Fictícia";
        }

        String[] colLabels = new String[totalCols];
        for (int j = 0; j < totalCols; j++) {
            colLabels[j] = (j < destinations) ? "Destino " + (j + 1) : "Destino Fictício";
        }

        String[] supplies = new String[totalRows];
        for (int i = 0; i < totalRows; i++) {
            supplies[i] = MathHelper.formatDouble(tableau.getSupplies()[i]);
        }

        String[] demands = new String[totalCols];
        for (int j = 0; j < totalCols; j++) {
            demands[j] = MathHelper.formatDouble(tableau.getDemands()[j]);
        }

        String[][] unitCosts = new String[totalRows][totalCols];
        for (int i = 0; i < totalRows; i++) {
            for (int j = 0; j < totalCols; j++) {
                boolean isDummy = (i >= origins || j >= destinations);
                double cost = isDummy ? 0.0 : problem.getCosts()[i][j];
                unitCosts[i][j] = MathHelper.formatDouble(cost);
            }
        }

        return new TableauHeader(rowLabels, colLabels, unitCosts, supplies, demands);
    }
}
