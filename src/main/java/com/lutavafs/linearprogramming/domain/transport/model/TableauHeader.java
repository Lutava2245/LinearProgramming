package com.lutavafs.linearprogramming.domain.transport.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class TableauHeader {

    private String[] rowLabels;

    private String[] colLabels;

    private String[][] unitCosts;

    private String[] supplies;

    private String[] demands;

}
