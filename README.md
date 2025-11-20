# Проект по дисциплине «Теория и практика многопоточности»

Тема: Callable и Future, ScheduledExecutorService, PeriodicDataAggregator.

## Как запустить

1. Откройте папку проекта в IntelliJ IDEA как Maven-проект (File → Open → pom.xml).
2. Дождитесь, пока зависимости подгрузятся.
3. В дереве проекта найдите нужный класс в пакете `org.example.multithreading`.
4. Запускайте нужный пример через `Run`:
   - `Part1CancelLongTask` — демонстрация Future и отмены задачи.
   - `Part2InvokeAllExample` — запуск нескольких задач через `invokeAll()`.
   - `Part3ScheduledExample` — периодическая задача через `ScheduledExecutorService`.
   - `PeriodicDataAggregator` — реализация сервиса периодической агрегации данных.
