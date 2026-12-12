package com.lutavafs.linearprogramming.domain.transport.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BalanceType {
    BALANCED("Balanceado"),
    DUMMY_ORIGIN("Origem Fictícia"),
    DUMMY_DESTINATION("Destino Fictício");

    private final String title;
}
