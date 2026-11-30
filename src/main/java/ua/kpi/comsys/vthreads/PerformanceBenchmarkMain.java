package ua.kpi.comsys.vthreads;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;

public class PerformanceBenchmarkMain {

    private static final int WARM_UP_REQUESTS = 1000;
    private static final int TEST_REQUESTS = 10000;

    public static void main(String[] args) throws Exception {

        SearchQuery query = new SearchQuery(
                "KBP",
                "LHR",
                LocalDate.now().plusMonths(1)
        );

        try (ThreadPoolAggregator aggregator =
                     new ThreadPoolAggregator()) {

            benchmark("ThreadPoolExecutor", aggregator, query);
        }

        try (CompletableFutureAggregator aggregator =
                     new CompletableFutureAggregator()) {

            benchmark("CompletableFuture", aggregator, query);
        }

        try (VirtualThreadAggregator aggregator =
                     new VirtualThreadAggregator()) {

            benchmark("Virtual Threads", aggregator, query);
        }
    }

    private static void benchmark(
            String name,
            FlightHotelAggregator aggregator,
            SearchQuery query
    ) throws Exception {

        System.out.println("\n========================================");
        System.out.println(name);
        System.out.println("========================================");

        // Фаза прогріву
        System.out.println("Прогрів: " + WARM_UP_REQUESTS + " запитів");

        executeRequests(aggregator, query, WARM_UP_REQUESTS);

        // Підготовка до вимірювання
        System.gc();

        ThreadMXBean threadBean =
                ManagementFactory.getThreadMXBean();

        threadBean.resetPeakThreadCount();

        // Основна фаза тестування
        System.out.println("Тестування: " + TEST_REQUESTS + " запитів");

        long startTime = System.nanoTime();

        long[] latencies =
                executeRequests(aggregator, query, TEST_REQUESTS);

        long endTime = System.nanoTime();

        double totalTimeSeconds =
                (endTime - startTime) / 1_000_000_000.0;

        double throughput =
                TEST_REQUESTS / totalTimeSeconds;

        // Пікова кількість платформних потоків
        int peakThreadCount = threadBean.getPeakThreadCount();

        // Використання Heap-пам'яті
        Runtime runtime = Runtime.getRuntime();

        double heapUsage =
                (runtime.totalMemory() - runtime.freeMemory())
                        / (1024.0 * 1024.0);

        // Сортування затримок
        Arrays.sort(latencies);

        double p50 = percentile(latencies, 50);
        double p95 = percentile(latencies, 95);
        double p99 = percentile(latencies, 99);

        // Виведення результатів
        System.out.printf(
                "Загальний час виконання: %.2f с%n",
                totalTimeSeconds
        );

        System.out.printf(
                "Пропускна здатність: %.2f запитів/с%n",
                throughput
        );

        System.out.printf("p50 latency: %.2f мс%n", p50);
        System.out.printf("p95 latency: %.2f мс%n", p95);
        System.out.printf("p99 latency: %.2f мс%n", p99);

        System.out.println(
                "Пікова кількість платформних потоків: "
                        + peakThreadCount
        );

        System.out.printf(
                "Використання Heap-пам'яті: %.2f МБ%n",
                heapUsage
        );
    }

    private static long[] executeRequests(
            FlightHotelAggregator aggregator,
            SearchQuery query,
            int requestCount
    ) throws Exception {

        long[] latencies = new long[requestCount];

        try (ExecutorService executor =
                     Executors.newVirtualThreadPerTaskExecutor()) {

            List<Future<Long>> futures = new ArrayList<>();

            for (int i = 0; i < requestCount; i++) {

                long requestStartTime = System.nanoTime();

                futures.add(executor.submit(() -> {

                    aggregator.aggregateOffers(query);

                    return System.nanoTime() - requestStartTime;
                }));
            }

            for (int i = 0; i < requestCount; i++) {
                latencies[i] = futures.get(i).get();
            }
        }

        return latencies;
    }

    private static double percentile(
            long[] sortedValues,
            double percentile
    ) {

        int index = (int) Math.ceil(
                percentile / 100.0 * sortedValues.length
        ) - 1;

        return sortedValues[index] / 1_000_000.0;
    }
}