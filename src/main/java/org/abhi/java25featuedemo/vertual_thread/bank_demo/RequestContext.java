package org.abhi.java25featuedemo.vertual_thread.bank_demo;

/**
 * Immutable data of ONE incoming request (one bank dashboard request).
 * It is stored in a ScopedValue (see RequestScope) so it never has to be passed
 * as a method parameter and is inherited by every subtask of the request.
 */
public record RequestContext(String requestId, String customerId, String tenantId) {
}
