package com.lutavafs.linearprogramming.domain.transport.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Representa os diferentes tipos de balanceamento em problemas de transporte.
 */
@Getter
@AllArgsConstructor
public enum BalanceType {
    /**
     * Problema já balanceado.
     */
    BALANCED("Balanceado"),
    /**
     * Problema com demanda maior que oferta, sendo necessário uma origem fictícia.
     */
    DUMMY_ORIGIN("Origem Fictícia"),
    /**
     * Problema com oferta maior que demanda, sendo necessário um destino fictício.
     */
    DUMMY_DESTINATION("Destino Fictício");

    private final String title;
}
