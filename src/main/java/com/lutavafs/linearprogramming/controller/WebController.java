package com.lutavafs.linearprogramming.controller;

import com.lutavafs.linearprogramming.domain.simplex.model.SimplexProblem;
import com.lutavafs.linearprogramming.domain.simplex.model.SimplexResult;
import com.lutavafs.linearprogramming.domain.transport.model.TransportationProblem;
import com.lutavafs.linearprogramming.domain.transport.model.TransportationResult;
import com.lutavafs.linearprogramming.solver.Solver;
import com.lutavafs.linearprogramming.solver.impl.SimplexSolver;
import com.lutavafs.linearprogramming.solver.impl.TransportationSolver;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controller para gerenciar templates da landing page, algoritmo Simplex e
 * problema de transporte.
 *
 * @see Solver
 */
@RequiredArgsConstructor
@Controller
public class WebController {

    private final SimplexSolver simplexSolver;

    private final TransportationSolver transportationSolver;

    /**
     * Exibe a landing page do projeto.
     *
     * @return o template HTML contendo landing page.
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * Exibe formulário para calculadora do Simplex.
     *
     * @param model modelo que armazena os atributos exibidos pelo template do
     *              Simplex.
     * @return o template HTML contendo formulário do Simplex.
     */
    @GetMapping("/simplex")
    public String simplex(Model model) {
        model.addAttribute("simplexProblem", new SimplexProblem());
        model.addAttribute("simplexResult", null);
        return "simplex";
    }

    /**
     * Processa e exibe o resultado do cálculo do Simplex.
     *
     * @param problem       um objeto contendo o problema de Simplex para calcular.
     * @param bindingResult interface que contém os resultados da validação do
     *                      formulário.
     * @param model         modelo que armazena os atributos exibidos pelo template do
     *                      Simplex.
     * @return o template HTML contendo o resultado do Simplex.
     */
    @PostMapping("/simplex/calculate")
    public String simplexCalculate(@Valid @ModelAttribute SimplexProblem problem, BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage", "Dados inválidos enviados no formulário. Verifique os campos.");
            return "simplex";
        }

        SimplexResult result = simplexSolver.calculate(problem);

        model.addAttribute("simplexResult", result);
        return "simplex-result";
    }

    /**
     * Exibe formulário para calculadora do problema de transporte.
     *
     * @param model modelo que armazena os atributos exibidos pelo template do
     *              problema de transporte.
     * @return o template HTML contendo formulário do problema de transporte.
     */
    @GetMapping("/transport")
    public String transportation(Model model) {
        model.addAttribute("transportationProblem", new TransportationProblem());
        model.addAttribute("transportationResult", null);
        return "transport";
    }

    /**
     * Processa e exibe o resultado do problema de transporte.
     *
     * @param problem       um objeto contendo o problema de transporte para
     *                      calcular.
     * @param bindingResult interface que contém os resultados da validação do
     *                      formulário.
     * @param model         modelo que armazena os atributos exibidos pelo template do
     *                      problema de transporte.
     * @return o template HTML contendo o resultado do problema de transporte.
     */
    @PostMapping("/transport/calculate")
    public String transportationCalculate(@Valid @ModelAttribute TransportationProblem problem,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage", "Dados inválidos enviados no formulário. Verifique os campos.");
            return "transport";
        }

        TransportationResult result = transportationSolver.calculate(problem);

        model.addAttribute("transportationResult", result);
        return "transport-result";
    }
}
