package org.abhi.java25featuedemo.vertual_thread.bank_demo;

import java.time.Duration;

/**
 * Fake downstream (backend) services used by the dashboard demo.
 * Every method just sleeps for the simulated latency and logs through
 * RequestScope.log, so the log lines carry the request ids of the caller.
 */
public class BankingService {

    // Simulated latency of each downstream service (kept as constants, not magic numbers).
    private static final Duration ACCOUNTS_LATENCY = Duration.ofMillis(2000);
    private static final Duration TRANSACTIONS_LATENCY = Duration.ofMillis(3000);
    private static final Duration CUSTOMER_LATENCY = Duration.ofMillis(1500);
    private static final Duration LOANS_LATENCY = Duration.ofMillis(2500);

    /** Simulates a call to the accounts service (2s - finishes before the dashboard timeout). */
    public String getAccounts() throws InterruptedException {

        RequestScope.log("Fetching accounts");
        Thread.sleep(ACCOUNTS_LATENCY);
        RequestScope.log("Accounts fetched");

        return "Account Balance: 150000";
    }

    /** Simulates a call to the transactions service (3s - the slowest call). */
    public String getTransactions() throws InterruptedException {

        RequestScope.log("Fetching transactions");
        Thread.sleep(TRANSACTIONS_LATENCY);
        RequestScope.log("Transactions fetched");

        return "Recent Transactions: 10";
    }

    /** Simulates a call to the customer profile service (1.5s - the fastest call). */
    public String getCustomer() throws InterruptedException {

        RequestScope.log("Fetching customer profile");
        Thread.sleep(CUSTOMER_LATENCY);
        RequestScope.log("Customer profile fetched");

        return "Customer: Abhishek";
    }

    /** Simulates a call to the loans service (2.5s - exceeds the dashboard timeout). */
    public String getLoans() throws InterruptedException {

        RequestScope.log("Fetching loans");
        Thread.sleep(LOANS_LATENCY);
        RequestScope.log("Loans fetched");

        return "Active Loans: 2";
    }

    /** Simulates a downstream service that FAILS - used by the fail-fast scenario. */
    public String getFraudCheck() throws InterruptedException {

        RequestScope.log("Running fraud check");
        Thread.sleep(Duration.ofMillis(500));
        throw new IllegalStateException("Fraud service unavailable");
    }

    /** Accounts provider A (slower) - used by the first-response scenario. */
    public String getAccountsPrimary() throws InterruptedException {

        RequestScope.log("Fetching accounts from PRIMARY");
        Thread.sleep(Duration.ofMillis(1500));

        return "Account Balance: 150000 (primary)";
    }

    /** Accounts provider B (faster, so it wins the race) - used by the first-response scenario. */
    public String getAccountsBackup() throws InterruptedException {

        RequestScope.log("Fetching accounts from BACKUP");
        Thread.sleep(Duration.ofMillis(700));

        return "Account Balance: 150000 (backup)";
    }
}
