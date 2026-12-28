package com.lutavafs.linearprogramming.domain.simplex.enums;

import com.lutavafs.linearprogramming.domain.simplex.model.Constraint;

/**
 * Representa os tipos de restrição de uma {@link Constraint}.
 */
public enum ConstraintType {
    /**
     * Restrição menor ou igual (&#8804;).
     */
    LESS_EQUAL,
    /**
     * Restrição maior ou igual (&#8805;).
     */
    GREATER_EQUAL,
    /**
     * Restrição de igualdade (=).
     */
    EQUAL
}
