package org.example.multithreading;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Callable;

/**
 * Часть 1: демонстрация Future и отмены долгой задачи.
 */
public class Part1CancelLongTask {

    public static void main(String[] args) throws InterruptedException {
        ExecutorService executor = Executors.newSingleThreadExecutor();

        Callable<String> longCallable = () -> {
            try {
                System.out.println("Долгая задача стартовала");
                for (int i = 1; i <= 10; i++) {
                    TimeUnit.SECONDS.sleep(1);
                    System.out.println("Шаг " + i);
                }
                return "Задача успешно завершена";
            } catch (InterruptedException e) {
                System.out.println("Задача была прервана");
                Thread.currentThread().interrupt();
                return "Задача прервана";
            }
        };

        FutureTask<String> futureTask = new FutureTask<>(longCallable);
        executor.submit(futureTask);

        // Ждем 3 секунды, затем пытаемся отменить задачу
        TimeUnit.SECONDS.sleep(3);
        boolean cancelled = futureTask.cancel(true); // true = прервать, если выполняется
        System.out.println("Попытка отмены: " + cancelled);

        executor.shutdownNow();
    }
}
