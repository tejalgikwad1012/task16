package tejal;


import java.util.concurrent.*;

public class task16 {
    public static void main(String[] args) {
        // 1. Replace manual thread creation with ExecutorService
        ExecutorService executor = Executors.newFixedThreadPool(3); // 2. Create fixed thread pool

        // 3. Submit multiple tasks
        for (int i = 1; i <= 5; i++) {
            Runnable task = new Task(i);
            executor.submit(task);
        }

        // 4. Monitor task execution (using Future objects)
        Future<?> future1 = executor.submit(new Task(6));
        try {
        	
            System.out.println("Task 6 result: " + future1.get()); // Blocks until task completes
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Task execution failed: " + e.getMessage());
        }

        // 5. Gracefully shut down executor
        executor.shutdown();
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }

        // 6. Compare performance with traditional threads (simple benchmark)
        long startTime = System.nanoTime();
        executeWithExecutor();
        long executorTime = System.nanoTime() - startTime;

        startTime = System.nanoTime();
        executeWithRawThreads();
        long threadTime = System.nanoTime() - startTime;

        System.out.println("Executor time: " + executorTime + " ns");
        System.out.println("Raw thread time: " + threadTime + " ns");

        // 7. Handle task failures (example with Callable)
        Callable<String> failingTask = () -> {
            throw new RuntimeException("Task failed intentionally");
        };
        Future<String> failingFuture = executor.submit(failingTask);
        try {
            failingFuture.get();
        } catch (ExecutionException e) {
            System.out.println("Handled task failure: " + e.getCause().getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void executeWithExecutor() {
        ExecutorService exec = Executors.newFixedThreadPool(5);
        for (int i = 0; i < 10; i++) {
            exec.submit(new Task(i));
        }
        exec.shutdown();
    }

    static void executeWithRawThreads() {
        for (int i = 0; i < 10; i++) {
        	
            Thread t = new Thread(new Task(i));
            t.start();
        }
    }

    static class Task implements Runnable {
        private final int id;

        Task(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            System.out.println("Task " + id + " executed by " + Thread.currentThread().getName());
            try {
                Thread.sleep(1000); // Simulate work
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}