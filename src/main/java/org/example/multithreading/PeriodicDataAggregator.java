package org.example.multithreading;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Вторая часть задания: сервис PeriodicDataAggregator.
 * Каждые N секунд:
 *  - получает список идентификаторов сущностей;
 *  - асинхронно запрашивает данные для каждой сущности;
 *  - обрабатывает успешные результаты.
 */
public class PeriodicDataAggregator {

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private final ExecutorService workerPool =
            Executors.newFixedThreadPool(4);

    private final long periodSeconds;

    public PeriodicDataAggregator(long periodSeconds) {
        this.periodSeconds = periodSeconds;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::aggregate,
                0,
                periodSeconds,
                TimeUnit.SECONDS);
    }

    public void stop() {
        scheduler.shutdown();
        workerPool.shutdown();
    }

    // Основной периодический цикл
    private void aggregate() {
        System.out.println("\n=== Новый цикл агрегатора ===");
        List<String> entityIds = getEntityIds();

        List<Callable<EntityData>> tasks = new ArrayList<>();
        for (String id : entityIds) {
            tasks.add(() -> requestDataFromExternalSource(id));
        }

        try {
            List<Future<EntityData>> futures = workerPool.invokeAll(tasks);

            for (int i = 0; i < futures.size(); i++) {
                String id = entityIds.get(i);
                Future<EntityData> future = futures.get(i);

                try {
                    EntityData data = future.get();
                    processSuccessfulResult(data);
                } catch (ExecutionException e) {
                    // Исключения, возникшие в задаче, оборачиваются в ExecutionException
                    System.err.println("Ошибка при запросе данных для " + id + ": "
                            + e.getCause().getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Цикл агрегатора был прерван");
        }
    }

    // Имитируем получение списка идентификаторов (например, коды валют)
    private List<String> getEntityIds() {
        return Arrays.asList("USD", "EUR", "GBP", "JPY");
    }

    // Имитация внешнего источника с задержкой и случайными ошибками
    private EntityData requestDataFromExternalSource(String id) throws Exception {
        int delayMillis = ThreadLocalRandom.current().nextInt(500, 1500);
        TimeUnit.MILLISECONDS.sleep(delayMillis);

        // 30% шанс сгенерировать ошибку
        if (ThreadLocalRandom.current().nextInt(10) < 3) {
            throw new Exception("Симулированная ошибка внешнего сервиса для " + id);
        }

        double value = 50 + ThreadLocalRandom.current().nextDouble() * 50; // 50..100
        return new EntityData(id, value, Instant.now());
    }

    // Обработка успешного результата (логирование / сохранение)
    private void processSuccessfulResult(EntityData data) {
        System.out.println("Обработан результат: " + data);
    }

    // Простая модель данных
    private static class EntityData {
        private final String id;
        private final double value;
        private final Instant timestamp;

        public EntityData(String id, double value, Instant timestamp) {
            this.id = id;
            this.value = value;
            this.timestamp = timestamp;
        }

        @Override
        public String toString() {
            return "EntityData{" +
                    "id='" + id + '\'' +
                    ", value=" + value +
                    ", timestamp=" + timestamp +
                    '}';
        }
    }

    // Точка входа для демонстрации работы агрегатора
    public static void main(String[] args) throws InterruptedException {
        PeriodicDataAggregator aggregator = new PeriodicDataAggregator(5);
        aggregator.start();

        // Даём агрегатору поработать несколько циклов
        TimeUnit.SECONDS.sleep(16);
        aggregator.stop();
    }
}
