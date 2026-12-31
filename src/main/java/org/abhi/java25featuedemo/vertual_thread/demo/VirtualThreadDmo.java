package org.abhi.java25featuedemo.vertual_thread.demo;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

public class VirtualThreadDmo {

    static void main() {

        try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
            long t0 = System.nanoTime();
            var futures = IntStream.range(0, 100_000)
                    .mapToObj(i -> exec.submit(() -> { Thread.
                            sleep(50); return i; }))
                    .toList();
            for (var f : futures) f.get();
            long ms = (System.nanoTime() - t0) / 1_000_000;
            IO.println("Completed task in MS :="+ms);
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
