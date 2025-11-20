package org.example.multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Часть 2: список задач и одновременный запуск с помощью invokeAll().
 */
public class Part2InvokeAllExample {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(3);

        List<Callable<Integer>> tasks = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            final int taskId = i;
            tasks.add(() -> {
                int delay = ThreadLocalRandom.current().nextInt(1, 4); // 1..3 секунды
                System.out.println("Задача " + taskId + " стартовала, будет работать " + delay + " сек");
                TimeUnit.SECONDS.sleep(delay);
                System.out.println("Задача " + taskId + " завершилась");
                return delay;
            });
        }

        // Одновременный запуск всех задач
        List<Future<Integer>> futures = executor.invokeAll(tasks);

        System.out.println("Результаты:");
        for (int i = 0; i < futures.size(); i++) {
            int result = futures.get(i).get(); // блокируется до завершения конкретной задачи
            System.out.println("Задача " + (i + 1) + " работала " + result + " сек");
        }

        executor.shutdown();
    }
}
