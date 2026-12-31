package org.abhi.java25featuedemo.vertual_thread.bank_demo;

/**
 * A block of work that is allowed to throw checked exceptions.
 * Needed because ScopedValue.run(...) / Runnable.run() cannot throw checked exceptions,
 * so a dashboard scenario (which throws Exception from scope.join()) is passed as a Scenario
 * to RequestScope.run(...).
 */
@FunctionalInterface
public interface Scenario {

    void run() throws Exception;
}
