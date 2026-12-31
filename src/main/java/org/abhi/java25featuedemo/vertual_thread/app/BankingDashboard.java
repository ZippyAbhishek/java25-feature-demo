package org.abhi.java25featuedemo.vertual_thread.app;

import java.util.concurrent.StructuredTaskScope;

public class BankingDashboard {

    private static final ScopedValue<RequestContext> CONTEXT =  ScopedValue.newInstance();

    private static void log(String message) {

        RequestContext context = CONTEXT.get();

        IO.println(
                "[" + context.requestId() + "] " +
                        "[" + context.customerId() + "] " +
                        message
        );
    }

    private static String getAccounts() throws InterruptedException {

        log("Fetching accounts");
        Thread.sleep(2000);
        log("Accounts fetched");

        return "Account Balance: 150000";
    }

    private static String getTransactions() throws InterruptedException {

        log("Fetching transactions");
        Thread.sleep(3000);
        log("Transactions fetched");

        return "Recent Transactions: 10";
    }

    private static String getCustomer() throws InterruptedException {

        log("Fetching customer profile");
        Thread.sleep(1500);
        log("Customer profile fetched");

        return "Customer: Abhishek";
    }

    private static String getLoans() throws InterruptedException {

        log("Fetching loans");
        Thread.sleep(2500);
        log("Loans fetched");

        return "Active Loans: 2";
    }

    private static void getDashboard() throws Exception {

        try (var scope = StructuredTaskScope.<String>open()) {

            var accounts =
                    scope.fork(BankingDashboard::getAccounts);

            var transactions =
                    scope.fork(BankingDashboard::getTransactions);

            var loans =
                    scope.fork(BankingDashboard::getLoans);

            var customer =
                    scope.fork(BankingDashboard::getCustomer);

            // Wait for all subtasks
            scope.join();

            System.out.println("\n===== DASHBOARD =====");

            System.out.println(accounts.get());
            System.out.println(transactions.get());
            System.out.println(loans.get());
            System.out.println(customer.get());
        }
    }

    public static void main(String[] args) throws Exception {

        RequestContext context = new RequestContext(
                "REQ-1001",
                "CUST-101",
                "BANK-001"
        );

        ScopedValue.where(CONTEXT, context)
                .run(() -> {

                    try {
                        getDashboard();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
    }
}
