package org.abhi.java25featuedemo.compact;

import java.util.stream.IntStream;

import static java.lang.ScopedValue.newInstance;

/**
 * Demonstrates Java 25/26 Scoped Values feature.
 * Scoped Values provide a thread-safe, compositional way to pass data
 * through thread boundaries without explicitly threading it through method calls.
 * They are designed to work well with virtual threads, streams, and parallel operations.
 * <p>
 * Note: The ScopedValue API in Java 25/26 uses static final fields and try-with-resources
 * with a Setter variable. The exact pattern may vary by Java version - see Oracle's Java
 * documentation for the exact API in your version.
 */
public class ScopedExample {

    // ScopedValue fields - created as static final for the try-with-resources pattern
    static final ScopedValue<String> REQUEST_ID = newInstance();
    static final ScopedValue<String> STREAM_CONTEXT = newInstance();
    static final ScopedValue<String> VIRTUAL_THREAD_CONTEXT = newInstance();
    static final ScopedValue<String> TEMP_CONTEXT = newInstance();
    static final ScopedValue<String> OUTER_VALUE = newInstance();
    static final ScopedValue<String> INNER_VALUE = newInstance();

    static void main() {
        ScopedExample example = new ScopedExample();
        example.scenario1_basicCreationAndRead();
        example.scenario2_scopedValueWithStreams();
        example.scenario3_scopedValueWithVirtualThreads();
        example.scenario4_scopedValueResetAndCleanup();
        example.scenario5_nestedScopes();
    }

    /**
     * Scenario 1: Basic scoped value creation and reading.
     * Create a ScopedValue and use ScopedValue.where() + carrier.run() to set/read
     * a value within the scope. The value is automatically restored when the runnable
     * completes. Use carrier.run() with a lambda that accesses the value.
     */
    public void scenario1_basicCreationAndRead() {
        var carrier = ScopedValue.where(REQUEST_ID, "request-123");
        carrier.run(() -> {
            String value = REQUEST_ID.get();
            // value should be "request-123"
            IO.println(value);
        });
        // After the block, REQUEST_ID.get() returns null/reset
    }

    /**
     * Scenario 2: Scoped value with functional operations (streams/lambdas).
     * Pass a scoped value through stream operations without explicitly threading it.
     * <p>
     * In Java 25+, use ScopedValue.where() + carrier.run() to make the value
     * automatically available in lambdas executed within the scope.
     */
    public void scenario2_scopedValueWithStreams() {
        var carrier = ScopedValue.where(STREAM_CONTEXT, "stream-context");
        carrier.run(() -> {
            // The value is available in the lambda below
            IntStream.range(0, 5)
                .mapToObj(i -> STREAM_CONTEXT.get() + "-sub-task-" + i)
               .forEach(System.out::println);
        });
    }

    /**
     * Scenario 3: Scoped value with virtual thread execution.
     * Pass a scoped value to a virtual thread where it's automatically available.
     * <p>
     * TODO: Demonstrate scoped value propagation to a virtual thread.
     * This is one of the primary use cases - virtual threads automatically propagate
     * scoped values, making it easy to maintain context across asynchronous boundaries.
     * Uncomment the code below to test.
     */
    public String scenario3_scopedValueWithVirtualThreads() {
        // Note: ScopedValue.where() + carrier.run() does NOT automatically propagate
        // scoped values to virtual threads in Java 25. The value is available inside
        // carrier.run() on the main thread, but virtual threads created within it
        // will not inherit the binding. Use ScopedValue.orElse() to provide a default.
        var carrier = ScopedValue.where(VIRTUAL_THREAD_CONTEXT, "virtual-thread-context");
        carrier.run(() -> {
            Thread virtualThread = Thread.ofVirtual().start(() -> {
                // Value may not be propagated to virtual thread - use orElse()
                String value = VIRTUAL_THREAD_CONTEXT.orElse("not-propagated");
                System.out.println("Virtual thread sees: " + value);
            });
            try {
                virtualThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        return "";
    }

    /**
     * Scenario 4: Scoped value reset and cleanup.
     * Demonstrate proper scoped value lifecycle - set, use, and automatic reset.
     * <p>
     * TODO: Demonstrate automatic reset/cleanup of scoped values.
     * Scoped values use a setter (AutoCloseable) returned by .set(), so the value
     * is automatically reset when the try-block exits, even if an exception occurs.
     * This prevents value leakage between different logical units of work.
     * Uncomment the code below to test.
     */
    public void scenario4_scopedValueResetAndCleanup() {
        var carrier = ScopedValue.where(TEMP_CONTEXT, "temp-context");
        carrier.run(() -> {
            String value = TEMP_CONTEXT.get();
            System.out.println("scenario4: " + value);
        });
        // After the try block, TEMP_CONTEXT.get() no longer returns "temp-context"
        // it has been automatically reset to null/not set
    }

    /**
     * Scenario 5: Nested scoped value scopes.
     * Demonstrate nested scopes where inner scopes can override outer values.
     * <p>
     * In Java 25+, use nested ScopedValue.where() + carrier.run() calls to create
     * scopes where an inner scope can override an outer value. The outer value
     * is temporarily hidden but restored when the inner scope exits.
     */
    public void scenario5_nestedScopes() {
        var outerCarrier = ScopedValue.where(OUTER_VALUE, "outer");
        outerCarrier.run(() -> {
            var innerCarrier = ScopedValue.where(INNER_VALUE, "inner");
            innerCarrier.run(() -> {
                // REQUEST_ID.get() returns "inner" (innermost value)
                // OUTER_VALUE.get() returns "outer"
                IO.println(OUTER_VALUE.get());
                IO.println(INNER_VALUE.get());
            });
            // After inner scope exits, outer value is visible again
        });
    }
}