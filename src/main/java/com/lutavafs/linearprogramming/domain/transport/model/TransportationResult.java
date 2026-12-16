package com.lutavafs.linearprogramming.domain.transport.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class TransportationResult {
    
    private List<TransportationIteration> iterations;
    
    private List<TransportationRoute> routes;

    private BalanceInfo balanceInfo;

    private TableauHeader header;

    private String status;

    private String optimizationType;
    
    private String totalCost;

}
