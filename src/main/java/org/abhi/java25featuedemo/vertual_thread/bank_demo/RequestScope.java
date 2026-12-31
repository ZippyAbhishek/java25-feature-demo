package org.abhi.java25featuedemo.vertual_thread.bank_demo;

/**
 * Carries the RequestContext of the current request through a ScopedValue.
 *
 * Usage: bind once per request with RequestScope.run(context, scenario).
 * Inside that block every method and every StructuredTaskScope subtask that is
 * forked inherits the binding, so RequestScope.log(...) works without passing
 * requestId / customerId / tenantId around.
 */
public final class RequestScope {

    /** The ScopedValue holding the current request's context. Never bound -> get() throws. */
    public static final ScopedValue<RequestContext> CONTEXT = ScopedValue.newInstance();

    private RequestScope() {
        // utility class - not instantiable
    }

    /**
     * Binds the given context for the duration of one scenario and runs it.
     * ScopedValue.run takes a Runnable (no checked exceptions), so a checked
     * exception from the scenario is wrapped in RuntimeException.
     */
    public static void run(RequestContext context, Scenario scenario) {

        ScopedValue.where(CONTEXT, context).run(() -> {
            try {
                scenario.run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Single log helper for the whole demo. Reads the request context from the
     * ScopedValue instead of receiving the ids as parameters.
     * Must only be called inside RequestScope.run(...), otherwise get() throws.
     */
    public static void log(String message) {

        RequestContext context = CONTEXT.get();

        IO.println(
                "[" + context.requestId() + "] " +
                        "[" + context.customerId() + "] " +
                        "[" + context.tenantId() + "] " +
                        message
        );
    }
}
