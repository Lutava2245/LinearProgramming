package com.lutavafs.linearprogramming.domain.transport.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class TransportationRoute {

    private int originIndex;

    private int destinationIndex;

    private double quantity;

    private double unitCost;

    private boolean isDummy;

    public double subtotalCost() {
        return quantity * unitCost;
    }
}
