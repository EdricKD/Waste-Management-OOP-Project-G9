package model;

/**
 * A rule that any class can promise to follow.
 * Anything Collectable must be able to say how much waste it is holding.
 * Bin and Zone both follow this rule.
 */
public interface Collectable {
    // @return kilograms of waste currently waiting to be collected //
    double pendingWaste();
}
