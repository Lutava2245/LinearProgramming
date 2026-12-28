package com.lutavafs.linearprogramming.handler;

import com.lutavafs.linearprogramming.domain.simplex.enums.SimplexStatusResult;
import com.lutavafs.linearprogramming.domain.simplex.model.SimplexResult;
import com.lutavafs.linearprogramming.domain.transport.enums.TransportationStatusResult;
import com.lutavafs.linearprogramming.domain.transport.model.TransportationResult;
import com.lutavafs.linearprogramming.exception.SimplexConvergenceException;
import com.lutavafs.linearprogramming.exception.TransportationConvergenceException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Collections;

/**
 * Handler global para exceções da aplicação.
 * <p>
 * Esta classe é responsável por centralizar o tratamento de exceções,
 * fornecendo os recursos necessários para renderizar a página sem a quebrar.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Trata exceções do tipo {@code SimplexConvergenceException}, retornando um
     * {@link SimplexResult} vazio com o status {@code DEGENERATE_CYCLING}.
     *
     * @param ex    exceção do tipo {@code SimplexConvergenceException} lançada.
     * @param model interface que contem atributos para renderizar a página.
     * @return o template HTML do resultado do simplex contendo o
     *         {@link SimplexResult} vazio com o status.
     */
    @ExceptionHandler(SimplexConvergenceException.class)
    public String handleSimplexConvergence(SimplexConvergenceException ex, Model model) {
        SimplexResult errorResult = new SimplexResult(
                ex.getIterations(),
                SimplexStatusResult.DEGENERATE_CYCLING.getTitle(),
                "-",
                "NA",
                Collections.emptyMap());

        model.addAttribute("simplexResult", errorResult);
        model.addAttribute("errorMessage", ex.getMessage());

        return "simplex-result";
    }

    /**
     * Trata exceções do tipo {@code TransportationConvergenceException}, retornando
     * um {@link TransportationResult} com informações relevantes e status
     * {@code DEGENERATE_CYCLING}.
     * 
     * @param ex    exceção do tipo {@code TransportationConvergenceException}
     *              lançada.
     * @param model interface que contém atributos para renderizar a página.
     * @return o template HTML do resultado do transporte contendo o
     *         {@link TransportationResult} vazio com o status.
     */
    @ExceptionHandler(TransportationConvergenceException.class)
    public String handleTransportationConvergence(TransportationConvergenceException ex, Model model) {
        TransportationResult errorResult = new TransportationResult(
                ex.getIterations(),
                Collections.emptyList(),
                ex.getBalanceInfo(),
                ex.getHeader(),
                TransportationStatusResult.DEGENERATE_CYCLING.getTitle(),
                "-",
                "NA");

        model.addAttribute("transportationResult", errorResult);
        model.addAttribute("errorMessage", ex.getMessage());

        return "transport-result";
    }
}