package com.lutavafs.linearprogramming.domain.transport.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TransportationStatusResult {
    OPTIMAL("Solução ótima"),
    MULTIPLE_OPTIMAL("Múltiplas Soluções"),
    DEGENERATE_CYCLING("Degeneração");

    final String title;
}
