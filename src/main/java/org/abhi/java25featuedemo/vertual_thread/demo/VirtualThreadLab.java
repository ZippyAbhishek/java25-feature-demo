package org.abhi.java25featuedemo.vertual_thread.demo;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class VirtualThreadLab {

    private static final int TOTAL_TASKS = 500;

    private static final AtomicInteger completedTasks =
            new AtomicInteger();

    static void main(String[] args) throws Exception {

        System.out.println("Starting Platform Thread Experiment");

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(50)) {

            for (int i = 0; i < TOTAL_TASKS; i++) {

                int taskId = i;

                executor.submit(() -> {

                    String threadName =
                            Thread.currentThread().toString();
                    IO.println("Task:="+taskId+" threadName="+threadName);

                    try {

                        // Simulate database/API call
                        Thread.sleep(10000);

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }

                    completedTasks.incrementAndGet();
                });
            }
        }

        IO.println("Completed tasks:="+completedTasks);
    }
}
