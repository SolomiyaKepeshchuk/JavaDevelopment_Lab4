package ua.kpi.comsys.vthreads;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

public class ThreadPoolAggregator implements FlightHotelAggregator, AutoCloseable {

    private final ThreadPoolExecutor executor =
            new ThreadPoolExecutor(
                    100,
                    100,
                    0L,
                    TimeUnit.MILLISECONDS,
                    new LinkedBlockingQueue<>()
            );

    private final List<TravelProvider> providers = List.of(
            new TravelProvider("SkyScanner"),
            new TravelProvider("Booking"),
            new TravelProvider("Expedia")
    );

    @Override
    public AggregatedResult aggregateOffers(SearchQuery query) {
        long startTime = System.nanoTime();

        SearchQueryValidator.validate(query);

        List<Future<List<TravelOffer>>> futures = new ArrayList<>();

        for (TravelProvider provider : providers) {
            futures.add(executor.submit(
                    () -> provider.searchOffers(query)
            ));
        }

        List<TravelOffer> offers = new ArrayList<>();

        try {
            for (Future<List<TravelOffer>> future : futures) {
                try {
                    offers.addAll(future.get());
                } catch (ExecutionException e) {
                    // Ігноруємо результат провайдера, який завершився помилкою
                }
            }
        } catch (InterruptedException e) {
            for (Future<List<TravelOffer>> future : futures) {
                future.cancel(true);
            }

            Thread.currentThread().interrupt();
            throw new RuntimeException("Обробку запиту перервано", e);
        }

        long executionTimeMs = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );

        return new AggregatedResult(
                "TRACE-FLIGHT-" + UUID.randomUUID(),
                query,
                offers,
                executionTimeMs
        );
    }

    @Override
    public void close() {
        executor.close();
    }
}