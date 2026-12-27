package com.lutavafs.linearprogramming.solver.impl;

import java.util.*;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import com.lutavafs.linearprogramming.domain.common.enums.OptimizationType;
import com.lutavafs.linearprogramming.domain.transport.enums.BalanceType;
import com.lutavafs.linearprogramming.domain.transport.enums.TransportationStatusResult;
import com.lutavafs.linearprogramming.domain.transport.model.*;
import com.lutavafs.linearprogramming.exception.TransportationConvergenceException;
import com.lutavafs.linearprogramming.solver.Solver;
import com.lutavafs.linearprogramming.util.ArrayHelper;
import com.lutavafs.linearprogramming.util.MathHelper;

/**
 * Classe que realiza os cálculos do problema de transporte.
 */
@Service
public class TransportationSolver implements Solver<TransportationProblem, TransportationResult> {
    /**
     * Número máximo de iterações permitidas para o algoritmo de transporte para
     * evitar loops infinitos.
     * <p>
     * Em alguns casos, especialmente em problemas degenerados, o algoritmo
     * pode entrar em um loop infinito ou demorar muito para convergir para
     * uma solução ótima. Entretanto, é importante notar que atingir o limite
     * não garante que o problema seja degenerado. Em casos raros, o algoritmo
     * pode atingir o limite de iterações caso a solução ótima esteja longe do
     * ponto inicial ou se houver muitas variáveis e restrições.
     * </p>
     */
    private static final int MAX_ITERATIONS = 1000;

    /**
     * Calcula o resultado do problema de transporte para um problema dado.
     * <p>
     * O cálculo do problema de transporte envolve a criação do
     * {@link TransportationTableau} inicial, a iteração através de
     * {@link TransportationIteration}, e a determinação do
     * {@link TransportationStatusResult}.
     * </p>
     * 
     * @param problem problema de transporte a ser resolvido.
     * @return o resultado do problema de transporte, encapsulado em um
     *         {@link TransportationResult}.
     * @throws TransportationConvergenceException caso o problema atinja o limite
     *                                            de iterações, sendo um possível
     *                                            ciclo degenerado.
     */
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

    /**
     * Cria o {@link TransportationTableau} inicial para o problema de transporte.
     * <p>
     * O processo de construção compreende as seguintes etapas:
     * <ol>
     * <li>Determinar se o problema é balanceado ou não, comparando a oferta total
     * com a demanda total.</li>
     * <li>Se o problema não for balanceado, adicionar uma origem ou destino
     * fictício para equilibrar o problema.</li>
     * <li>Construir a matriz de custos balanceada, ajustando os sinais dos custos
     * com base no tipo de otimização (maximização ou minimização).</li>
     * <li>Inicializar as matrizes de alocação e de células básicas.</li>
     * <li>Preencher as ofertas e demandas, incluindo a oferta ou demanda fictícia,
     * se aplicável.</li>
     * </ol>
     * 
     * @param problem o problema de transporte para o qual o tableau será criado.
     * @return o tableau inicial criado
     */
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

    /**
     * Aplica o método do canto noroeste para inicializar as alocações no tableau de
     * transporte.
     * <p>
     * O método do canto noroeste é uma técnica para encontrar uma solução inicial
     * viável para o problema de transporte. Ele começa na célula do canto noroeste
     * da matriz de alocações e aloca o máximo possível de oferta e demanda,
     * movendo-se
     * para a direita ou para baixo na matriz até que todas as ofertas e demandas
     * sejam atendidas.
     * <p>
     * Caso aconteça de haver um empate onde a oferta e a demanda se esgotam juntas,
     * é avançada 1 célula, sendo definida como básica e com alocação 0. Isso
     * garante
     * que haja {@code m+n−1} básicas.
     * </p>
     * 
     * @param tableau o tableau de transporte que será inicializado com as alocações
     *                do método do canto noroeste.
     */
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

            boolean supplyExhausted = supplies[i] < MathHelper.EPSILON;
            boolean demandExhausted = demands[j] < MathHelper.EPSILON;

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

    /**
     * Itera através do tableau de transporte, utilizando o MODI até que uma solução
     * ótima seja encontrada ou até que o número máximo de iterações seja atingido.
     * 
     * @param problem    o problema de transporte a ser resolvido.
     * @param tableau    o tableau de transporte que será iterado.
     * @param iterations uma lista para armazenar as iterações do processo de
     *                   resolução.
     * @return o status do resultado do transporte, indicando se a solução é ótima
     *         ou se existem múltiplas soluções ótimas.
     * @throws TransportationConvergenceException caso o problema atinja o limite
     *                                            de iterações, sendo um possível
     *                                            ciclo degenerado.
     */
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
        throw new TransportationConvergenceException(iterations, tableau.getBalanceInfo(),
                buildTableauHeader(problem, tableau));

    }

    /**
     * Determina o status do resultado do transporte com base nos custos reduzidos e
     * nas células básicas do tableau.
     * <p>
     * O método verifica se existem células não básicas com custos reduzidos
     * próximos de zero. Se tais células não forem encontradas, o resultado é
     * considerado ótimo. Caso contrário, isso indica que há ao menos uma célula não
     * básica com custo reduzido zero e que o problema possui mútiplas soluções
     * ótimas. Em soluções degeneradas, isso pode não corresponder a outra solução.
     * </p>
     * 
     * @param tableau o tableau de transporte que contém os custos reduzidos e as
     *                células básicas.
     * @return o status do resultado do transporte, indicando se a solução é ótima
     *         ou se existem múltiplas soluções ótimas.
     */
    private static @NonNull TransportationStatusResult getStatusResult(TransportationTableau tableau) {
        for (int i = 0; i < tableau.getReducedCosts().length; i++) {
            for (int j = 0; j < tableau.getReducedCosts()[i].length; j++) {
                if (!tableau.getIsBasic()[i][j] && Math.abs(tableau.getReducedCosts()[i][j]) < MathHelper.EPSILON) {
                    return TransportationStatusResult.MULTIPLE_OPTIMAL;
                }
            }
        }
        return TransportationStatusResult.OPTIMAL;
    }

    /**
     * Representa um nó no grafo bipartido de transporte, que pode ser uma origem ou
     * um destino.
     * 
     * @param isOrigin indica se o nó é uma origem (true) ou um destino (false).
     * @param index    o índice do nó na matriz de custos.
     */
    private record Node(boolean isOrigin, int index) {
    }

    /**
     * Aplica o método de distribuição modificada (MODI) para calcular os potenciais
     * u e v para o tableau de transporte.
     * <p>
     * O método de distribuição modificada é usado para determinar os potenciais u e
     * v associados às origens e destinos no tableau de transporte. Esses potenciais
     * são essenciais para calcular os custos reduzidos e identificar células
     * candidatas para entrar na base.
     * <p>
     * A base é um grafo bipartido: origens e destinos são nós {@link Node}, cada
     * célula básica
     * é uma aresta, e as células não básicas são arestas ausentes. O método de
     * busca em largura (BFS) é usado para encontrar o caminho entre a linha e a
     * coluna da célula de entrada, construindo o circuito fechado.
     * <p>
     * Cada aresta do grafo bipartido vale {@code u + v = custo}, e para iniciar as
     * equações, se define {@code u[0] = 0}. Se algum nó não for alcançado, a base
     * não é uma árvore conectada e a exceção é lançada.
     * </p>
     * 
     * @param tableau o tableau de transporte para o qual os potenciais u e v serão
     *                calculados.
     * @throws IllegalStateException caso nem todas as origens e todos os destinos
     *                               estejam conectados.
     */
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

    /**
     * Calcula os custos reduzidos para o tableau de transporte com base nos
     * potenciais u e v.
     * <p>
     * Os custos reduzidos são calculados para cada célula não básica no tableau de
     * transporte. Enviar uma unidade por essa rota melhora o objetivo. O custo
     * reduzido é dado pela fórmula:
     * 
     * <pre>
     *     custo reduzido = custo da célula no tableau - u[i] - v[j]
     * </pre>
     * 
     * onde u[i] é o potencial associado à origem i e v[j] é o potencial associado
     * ao destino j. Células básicas não têm custos reduzidos calculados.
     * 
     * @param tableau o tableau de transporte para o qual os custos reduzidos serão
     *                calculados.
     */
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

    /**
     * Encontra a célula de entrada no tableau de transporte, a célula não
     * básica com o menor custo reduzido.
     * <p>
     * A célula de entrada é determinada percorrendo todas as células não básicas no
     * tableau e selecionando aquela com o menor custo reduzido. Se não houver
     * células não básicas com custo reduzido negativo, o método retorna null,
     * indicando que a solução atual é ótima.
     * </p>
     * 
     * @param tableau o tableau de transporte no qual a célula de entrada será
     *                encontrada.
     * @return um array contendo as coordenadas da célula de entrada [linha,
     *         coluna], ou null se não houver célula de entrada.
     */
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

    /**
     * Encontra um circuito fechado no tableau de transporte a partir de uma célula
     * de entrada especificada.
     * <p>
     * O circuito é construído percorrendo um grafo bipartido (linhas e colunas são
     * nós, células básicas são arestas) para achar o único caminho, pela árvore da
     * base, entre a linha e a coluna da célula de entrada.
     * 
     * @param isBasic  uma matriz booleana indicando quais células são básicas no
     *                 tableau.
     * @param enterRow o índice da linha da célula de entrada.
     * @param enterCol o índice da coluna da célula de entrada.
     * @return uma lista de passos que formam o circuito fechado.
     * @throws IllegalStateException caso o circuito não possa ser fechado.
     */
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

    /**
     * Aplica o circuito encontrado no tableau de transporte, ajustando as alocações
     * e atualizando as células básicas.
     * <p>
     * O método percorre o circuito, determinando o valor de theta (θ) como
     * o mínimo das alocações nas células com sinal negativo. Em seguida, ajusta
     * as alocações ao longo do circuito, adicionando ou subtraindo theta conforme
     * indicado pelos sinais dos passos do circuito. A célula de entrada é marcada
     * como básica, e a célula de saída (se houver) é marcada como não básica.
     * <p>
     * {@code leavingCell} nunca é {@code null} porque pelo menos uma deve zerar e
     * sair. Em empates, só uma célula sai e as demais ficam básicas com valor
     * {@code 0}.
     * 
     * @param tableau      o tableau de transporte no qual o circuito será aplicado.
     * @param circuit      uma lista de passos que formam o circuito fechado.
     * @param enteringCell um array contendo as coordenadas da célula de entrada
     *                     [linha, coluna].
     * @return um objeto PivotStep contendo informações sobre a célula de entrada, a
     *         célula de saída e o valor de theta aplicado.
     */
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
            if (step.sign() == -1 && allocations[step.row()][step.col()] < MathHelper.EPSILON) {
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

    /**
     * Gera uma instância de {@link TransportationIteration} representando o estado
     * atual do tableau de transporte.
     * <p>
     * O método coleta informações sobre as alocações, células básicas, potenciais u
     * e v, custos reduzidos e o passo de pivô atual, formatando-os para
     * apresentação.
     * <p>
     * A iteração representa um snapshot do estado antes da pivotagem, então as
     * variáveis alocadas representam o estado logo antes da troca. Quando o
     * problema
     * é de maximização, os valores de {@code u}, {@code v} e os custos reduzidos
     * possuem sinal trocado.
     * <p>
     * Nas iterações de canto noroeste, os potenciais {@code u} e {@code v} são
     * definidos
     * como {@code null}, assim como o {@link PivotStep} quando a iteração é a
     * final.
     * </p>
     * 
     * @param problem      o problema de transporte para o qual a iteração está
     *                     sendo gerada.
     * @param title        o título da iteração, descrevendo o estado atual do
     *                     tableau.
     * @param allocations  as alocações no tableau.
     * @param isBasic      uma matriz booleana indicando quais células são básicas.
     * @param u            os potenciais associados às linhas.
     * @param v            os potenciais associados às colunas.
     * @param reducedCosts os custos reduzidos.
     * @param step         o passo de pivô atual.
     * @return uma instância de {@link TransportationIteration} representando o
     *         estado atual do tableau de transporte.
     */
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

    /**
     * Gera o resultado final do problema de transporte, incluindo as rotas, custo
     * total, status e informações do tableau.
     * <p>
     * O método percorre as alocações no tableau, identificando as rotas utilizadas
     * e calculando o custo total com base nas quantidades alocadas e nos custos
     * unitários.
     * </p>
     * 
     * @param problem    o problema de transporte para o qual o resultado está sendo
     *                   gerado.
     * @param tableau    o tableau de transporte que contém as alocações finais.
     * @param status     o status do resultado do transporte, indicando se a solução
     *                   é ótima ou se existem múltiplas soluções ótimas.
     * @param iterations uma lista de iterações que descrevem o processo de
     *                   resolução do problema.
     * @return uma instância de {@link TransportationResult} representando o
     *         resultado final do problema de transporte.
     */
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

    /**
     * Constrói o cabeçalho do tableau de transporte com base nas informações do
     * problema e do tableau.
     * <p>
     * O cabeçalho inclui rótulos para as linhas e colunas, custos unitários,
     * ofertas e demandas.
     * </p>
     * 
     * @param problem o problema de transporte para o qual o cabeçalho está sendo
     *                construído.
     * @param tableau o tableau de transporte que contém as alocações.
     * @return uma instância de {@link TableauHeader} representando o cabeçalho do
     *         tableau.
     */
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
