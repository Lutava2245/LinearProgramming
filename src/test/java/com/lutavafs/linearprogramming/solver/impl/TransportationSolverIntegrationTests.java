package com.lutavafs.linearprogramming.solver.impl;

import com.lutavafs.linearprogramming.domain.transport.model.TransportationResult;
import org.junit.jupiter.api.Test;

import static com.lutavafs.linearprogramming.util.TransportationTestFactory.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;

public class TransportationSolverIntegrationTests {

    private final TransportationSolver solver = new TransportationSolver();

    @Test
    public void optimalBalancedMaxTest() {
        TransportationResult result = solver.calculate(getBalancedMaxExample());
        TransportationResult expectedResult = getBalancedMaxExampleResult();

        assertIterableEquals(expectedResult.getIterations(), result.getIterations());
        assertIterableEquals(expectedResult.getRoutes(), result.getRoutes());
        assertEquals(expectedResult.getBalanceInfo(), result.getBalanceInfo());
        assertEquals(expectedResult.getStatus(), result.getStatus());
        assertEquals(expectedResult.getTotalCost(), result.getTotalCost());
    }

    @Test
    public void optimalBalancedMinTest() {
        TransportationResult result = solver.calculate(getBalancedMinExample());
        TransportationResult expectedResult = getBalancedMinExampleResult();

        assertIterableEquals(expectedResult.getIterations(), result.getIterations());
        assertIterableEquals(expectedResult.getRoutes(), result.getRoutes());
        assertEquals(expectedResult.getBalanceInfo(), result.getBalanceInfo());
        assertEquals(expectedResult.getStatus(), result.getStatus());
        assertEquals(expectedResult.getTotalCost(), result.getTotalCost());
    }

    @Test
    public void optimalDummyDestinationMaxTest() {
        TransportationResult result = solver.calculate(getDummyDestinationMaxExample());
        TransportationResult expectedResult = getDummyDestinationMaxExampleResult();

        assertIterableEquals(expectedResult.getIterations(), result.getIterations());
        assertIterableEquals(expectedResult.getRoutes(), result.getRoutes());
        assertEquals(expectedResult.getBalanceInfo(), result.getBalanceInfo());
        assertEquals(expectedResult.getStatus(), result.getStatus());
        assertEquals(expectedResult.getTotalCost(), result.getTotalCost());
    }

    @Test
    public void optimalDummyOriginMinTest() {
        TransportationResult result = solver.calculate(getDummyOriginMinExample());
        TransportationResult expectedResult = getDummyOriginMinExampleResult();

        assertIterableEquals(expectedResult.getIterations(), result.getIterations());
        assertIterableEquals(expectedResult.getRoutes(), result.getRoutes());
        assertEquals(expectedResult.getBalanceInfo(), result.getBalanceInfo());
        assertEquals(expectedResult.getStatus(), result.getStatus());
        assertEquals(expectedResult.getTotalCost(), result.getTotalCost());
    }
}
