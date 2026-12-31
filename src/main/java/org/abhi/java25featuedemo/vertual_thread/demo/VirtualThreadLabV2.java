package org.abhi.java25featuedemo.vertual_thread.demo;


import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;



public class VirtualThreadLabV2 {

    private static final int TOTAL_TASKS = 10_000;

    private static final AtomicInteger completedTasks =
            new AtomicInteger();

    static void main(String[] args) throws Exception {

        System.out.println("Starting Virtual Thread Experiment");

        long startTime = System.currentTimeMillis();

        try (ExecutorService executor =
                     Executors.newVirtualThreadPerTaskExecutor()) {

            for (int i = 0; i < TOTAL_TASKS; i++) {

                int taskId = i;

                executor.submit(() -> {

                    Thread currentThread =
                            Thread.currentThread();

                    if (taskId < 10) {
                        IO.println("Task := "+taskId +" Virtual:="+currentThread.isVirtual()+ " Thread:="+currentThread);
                    }

                    try {

                        // Simulate blocking I/O
                        Thread.sleep(10000);

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();
                    }

                    completedTasks.incrementAndGet();
                });
            }
        }

        long endTime = System.currentTimeMillis();
        IO.println("Completed:="+completedTasks);
        IO.println("Total execution time in ms:="+ (endTime - startTime));
    }
}
