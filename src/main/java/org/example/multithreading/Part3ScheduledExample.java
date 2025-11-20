package org.example.multithreading;

import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Часть 3: периодическая задача с использованием ScheduledExecutorService.
 */
public class Part3ScheduledExample {

    public static void main(String[] args) throws InterruptedException {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        Runnable backgroundTask = () ->
                System.out.println(LocalTime.now() + " — проверка статуса системы...");

        // initialDelay = 0, период = 5 секунд
        scheduler.scheduleAtFixedRate(backgroundTask, 0, 5, TimeUnit.SECONDS);

        // Даём поработать некоторое время для демонстрации (20 секунд)
        TimeUnit.SECONDS.sleep(20);
        scheduler.shutdown();
    }
}
