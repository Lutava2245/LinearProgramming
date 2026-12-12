package com.lutavafs.linearprogramming.domain.transport.model;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class PivotStep {

    @NotNull
    private int[] enteringCell;

    @NotNull
    private int[] leavingCell;

    @NotNull
    private String theta;

    @NotNull
    private List<CircuitStep> circuit;

}