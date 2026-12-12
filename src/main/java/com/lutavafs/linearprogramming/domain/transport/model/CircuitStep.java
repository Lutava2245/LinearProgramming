package com.lutavafs.linearprogramming.domain.transport.model;

public record CircuitStep(int row, int col, int sign) {
    public String formatted() {
        return String.format("(%d, %d) [%sθ]", row + 1, col + 1, sign > 0 ? "+" : "-");
    }
}
