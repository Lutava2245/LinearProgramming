package com.lutavafs.linearprogramming.domain.transport.model;

import com.lutavafs.linearprogramming.domain.transport.enums.BalanceType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BalanceInfo {

    @NotNull
    private BalanceType type;

    @NotNull
    private String totalSupply;

    @NotNull
    private String totalDemand;

    @NotNull
    private String dummyAmount;

}
