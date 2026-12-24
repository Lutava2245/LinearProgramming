package com.lutavafs.linearprogramming.domain.transport.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Representa os diferentes tipos de balanceamento em problemas de transporte.
 * <p>
 * Os tipos de balanceamento são:
 * <ul>
 * <li>{@link #BALANCED}: O problema de transporte está balanceado.</li>
 * <li>{@link #DUMMY_ORIGIN}: O problema de transporte possui uma origem
 * fictícia para balanceamento.</li>
 * <li>{@link #DUMMY_DESTINATION}: O problema de transporte possui um destino
 * fictício para balanceamento.</li>
 * </ul>
 * </p>
 */
@Getter
@AllArgsConstructor
public enum BalanceType {
    BALANCED("Balanceado"),
    DUMMY_ORIGIN("Origem Fictícia"),
    DUMMY_DESTINATION("Destino Fictício");

    private final String title;
}
