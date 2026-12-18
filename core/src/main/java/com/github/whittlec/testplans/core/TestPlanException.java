package com.github.whittlec.testplans.core;

/**
 * Thrown when a feature file cannot be read, parsed or rendered.
 */
public class TestPlanException extends RuntimeException {

    public TestPlanException(String message) {
        super(message);
    }

    public TestPlanException(String message, Throwable cause) {
        super(message, cause);
    }
}
