/**
 * Fornece o motor de cálculo e as estruturas de dados para a resolução
 * de problemas de transporte utilizando o Método de Distribuição Modificada
 * (MODI).
 * <p>
 * Esta camada é independente de framework web e encapsula toda a lógica
 * matemática do sistema. A arquitetura interna é dividida entre:
 * <ul>
 * <li>{@link com.lutavafs.linearprogramming.domain.transport.model.TransportationTableau}:
 * Estado de trabalho do algoritmo: custos (com o sinal trocado na maximização),
 * ofertas, demandas, alocações, células básicas, potenciais, custos reduzidos e
 * informações de balanceamento.</li>
 * <li>{@link com.lutavafs.linearprogramming.domain.transport.model.BalanceInfo}:
 * Informações do balanceamento: tipo (balanceado, origem fictícia ou destino
 * fictício), oferta e demanda totais e quantidade fictícia.</li>
 * <li>{@link com.lutavafs.linearprogramming.domain.transport.model.PivotStep}:
 * Registro de um pivô: célula que entra, célula que sai, θ e circuito de
 * compensação.</li>
 * <li>{@link com.lutavafs.linearprogramming.solver.impl.TransportationSolver}:
 * Orquestra o fluxo acima (balanceamento, Canto Noroeste, laço do MODI e
 * montagem do resultado) e lança
 * {@link com.lutavafs.linearprogramming.exception.TransportationConvergenceException}
 * ao atingir o limite de iterações.</li>
 * </ul>
 * <p>
 * Para uma explicação matemática detalhada da teoria por trás destas classes,
 * consulte o guia teórico do projeto em {@code docs/transportation.md}.
 *
 * @see com.lutavafs.linearprogramming.solver.impl.TransportationSolver
 * @see com.lutavafs.linearprogramming.domain.transport.model.TransportationTableau
 * @since 1.1
 */
package com.lutavafs.linearprogramming.domain.transport;