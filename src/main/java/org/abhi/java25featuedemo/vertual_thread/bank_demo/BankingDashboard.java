package org.abhi.java25featuedemo.vertual_thread.bank_demo;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.StructuredTaskScope;

/**
 * Banking dashboard demo - the entry point (main) and the five scenarios.
 *
 * Java 25 features shown:
 *  - Virtual threads: every subtask forked in a scope runs on its own virtual thread.
 *  - Structured concurrency (preview in Java 25): all "fetch" calls of one dashboard live
 *    inside one StructuredTaskScope, so no subtask can outlive the request.
 *  - ScopedValue: requestId / customerId / tenantId are bound once (RequestScope.run)
 *    and are inherited by every subtask, never passed as method parameters.
 *
 * Classes in this package:
 *  - RequestContext  : the immutable request data (record)
 *  - RequestScope    : the ScopedValue and the log helper
 *  - Scenario        : functional interface for work that may throw checked exceptions
 *  - BankingService  : fake downstream services (sleep + return a value)
 *  - BankingDashboard: this class - runs the scenarios below
 *
 * Scenarios (one method each, so they can be read in isolation):
 *  1. happyPath()           - all four calls run in parallel
 *  2. timeout()             - deadline: return only the data that finished in time
 *  3. failFast()            - one downstream call fails -> cancel the rest
 *  4. firstResponse()       - race primary vs backup provider, first success wins
 *  5. concurrentRequests()  - two requests at once, each with its own ScopedValue
 */
public class BankingDashboard {

    // Deadline for scenario 2: accounts (2s) and customer (1.5s) finish in time,
    // loans (2.5s) and transactions (3s) do not.
    private static final Duration DASHBOARD_TIMEOUT = Duration.ofMillis(2200);

    private final BankingService service = new BankingService();

    public static void main(String[] args) {

        new BankingDashboard().runAll();
    }

    /** Runs all five scenarios one after another with the same sample request context. */
    private void runAll() {

        RequestContext context = new RequestContext(
                "REQ-1001",
                "CUST-101",
                "BANK-001"
        );

        // Scenario 1: happy path, all four fetches in parallel (~3s total).
        RequestScope.run(context, this::happyPath);

        // Scenario 2: deadline exceeded -> partial dashboard.
        RequestScope.run(context, this::timeout);

        // Scenario 3: one call fails -> the rest are cancelled immediately.
        RequestScope.run(context, this::failFast);

        // Scenario 4: primary vs backup accounts provider, first success wins.
        RequestScope.run(context, this::firstResponse);

        // Scenario 5: two requests at the same time, each with its own ScopedValue context.
        concurrentRequests();
    }

    /**
     * SCENARIO 1 - Happy path.
     * Forks all four fetches as subtasks of one scope and waits in join().
     * Total time is the slowest call (~3s), not the sum of all calls (~9s).
     * Default joiner: if any subtask fails, join() throws FailedException and the
     * remaining subtasks are cancelled.
     */
    private void happyPath() throws Exception {

        try (var scope = StructuredTaskScope.<String>open()) {

            var accounts =
                    scope.fork(service::getAccounts);

            var transactions =
                    scope.fork(service::getTransactions);

            var loans =
                    scope.fork(service::getLoans);

            var customer =
                    scope.fork(service::getCustomer);

            // Wait for all subtasks to finish successfully.
            scope.join();

            IO.println("\n===== DASHBOARD =====");

            IO.println(accounts.get());
            IO.println(transactions.get());
            IO.println(loans.get());
            IO.println(customer.get());
        }
    }

    /**
     * SCENARIO 2 - Timeout and partial result.
     * Same four fetches, but the scope is opened with a timeout.
     * When the timeout expires the scope is cancelled (running subtasks are interrupted,
     * so Thread.sleep throws InterruptedException) and join() throws TimeoutException.
     * We then print only the subtasks whose state is SUCCESS - a partial dashboard
     * (in the run the interrupted ones report state UNAVAILABLE, i.e. no result).
     *
     * Note 1: after join() throws, Java does NOT allow Subtask.get() on the owner thread
     * ("join not called"), so each subtask records its own result in a ConcurrentHashMap
     * as soon as it is ready and we read from that map.
     * Note 2: close() (end of try-with-resources) still waits for the interrupted subtasks
     * to finish, so nothing is left running after the block.
     */
    private void timeout() throws Exception {

        Map<String, String> completed = new ConcurrentHashMap<>();

        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<String>awaitAllSuccessfulOrThrow(),
                config -> config.withTimeout(DASHBOARD_TIMEOUT))) {

            var accounts =
                    scope.fork(() -> record(completed, "Accounts", service.getAccounts()));

            var transactions =
                    scope.fork(() -> record(completed, "Transactions", service.getTransactions()));

            var loans =
                    scope.fork(() -> record(completed, "Loans", service.getLoans()));

            var customer =
                    scope.fork(() -> record(completed, "Customer", service.getCustomer()));

            try {
                scope.join();
            } catch (StructuredTaskScope.TimeoutException e) {
                IO.println("\n[timeout] Deadline of " + DASHBOARD_TIMEOUT.toMillis()
                        + " ms exceeded - returning partial dashboard");
            }

            IO.println("\n===== DASHBOARD (timed out after " + DASHBOARD_TIMEOUT.toMillis() + " ms) =====");

            printIfDone(completed, "Accounts    ", accounts);
            printIfDone(completed, "Transactions", transactions);
            printIfDone(completed, "Loans       ", loans);
            printIfDone(completed, "Customer    ", customer);
        }
    }

    /**
     * SCENARIO 3 - Fail fast.
     * The fraud-check subtask throws after 500 ms. With the default joiner, join() throws
     * FailedException right away and the other subtasks (accounts, transactions) are
     * cancelled, so the request does not wait 3s for transactions.
     * FailedException.getCause() is the exception thrown by the failed subtask.
     */
    private void failFast() throws Exception {

        try (var scope = StructuredTaskScope.<String>open()) {

            scope.fork(service::getAccounts);
            scope.fork(service::getTransactions);
            scope.fork(service::getFraudCheck);

            scope.join();

            IO.println("Should not reach this line");
        } catch (StructuredTaskScope.FailedException e) {
            IO.println("\n[failure] Dashboard failed fast: " + e.getCause().getMessage()
                    + " - other calls were cancelled");
        }
    }

    /**
     * SCENARIO 4 - First successful response wins.
     * Two providers for the same data are forked; Joiner.anySuccessfulResultOrThrow()
     * returns as soon as one succeeds and cancels the slower one.
     * join() returns the result of the winning subtask directly (backup wins here, 0.7s vs 1.5s).
     * Typical use: primary/backup service or a hedged request.
     */
    private void firstResponse() throws Exception {

        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<String>anySuccessfulResultOrThrow())) {

            scope.fork(service::getAccountsPrimary);
            scope.fork(service::getAccountsBackup);

            String balance = scope.join();

            IO.println("\n[first-response] " + balance);
        }
    }

    /**
     * SCENARIO 5 - Two requests at the same time.
     * Each request binds its OWN RequestContext with RequestScope.run(...) on its
     * own virtual thread. Subtasks inherit the binding of the request that forked them,
     * so log lines from the two dashboards show different requestId / customerId / tenantId
     * and never get mixed up.
     */
    private void concurrentRequests() {

        var requestA = new RequestContext("REQ-2001", "CUST-201", "BANK-001");
        var requestB = new RequestContext("REQ-2002", "CUST-202", "BANK-002");

        Thread threadA = Thread.ofVirtual().start(() -> runRequest(requestA));
        Thread threadB = Thread.ofVirtual().start(() -> runRequest(requestB));

        // Wait for both requests to finish before main returns.
        try {
            threadA.join();
            threadB.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            IO.println("[failure] concurrent requests interrupted");
        }
    }

    /** Runs one full happy-path dashboard request inside its own ScopedValue binding. */
    private void runRequest(RequestContext context) {

        try {
            RequestScope.run(context, this::happyPath);
        } catch (RuntimeException e) {
            IO.println("[" + context.requestId() + "] Dashboard failed: " + e.getMessage());
        }
    }

    /** Stores a fetched value in the partial-results map and returns it to the subtask. */
    private static String record(Map<String, String> completed, String label, String value) {

        completed.put(label, value);

        return value;
    }

    /**
     * Helper for scenario 2: print a subtask result only if it completed successfully,
     * otherwise show its state (the timeout-interrupted tasks report UNAVAILABLE).
     */
    private static void printIfDone(Map<String, String> completed, String label,
                                    StructuredTaskScope.Subtask<String> subtask) {

        if (subtask.state() == StructuredTaskScope.Subtask.State.SUCCESS) {
            IO.println(label + ": " + completed.get(label.trim()));
        } else {
            IO.println(label + ": unavailable (" + subtask.state() + ")");
        }
    }
}
