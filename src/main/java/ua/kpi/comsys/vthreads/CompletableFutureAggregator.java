package ua.kpi.comsys.vthreads;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

public class CompletableFutureAggregator implements FlightHotelAggregator, AutoCloseable {

    private final ExecutorService executor =
            Executors.newFixedThreadPool(100);

    private final List<TravelProvider> providers = List.of(
            new TravelProvider("SkyScanner"),
            new TravelProvider("Booking"),
            new TravelProvider("Expedia")
    );

    @Override
    public AggregatedResult aggregateOffers(SearchQuery query) {
        long startTime = System.nanoTime();

        SearchQueryValidator.validate(query);

        List<CompletableFuture<List<TravelOffer>>> futures =
                new ArrayList<>();

        for (TravelProvider provider : providers) {
            CompletableFuture<List<TravelOffer>> future =
                    CompletableFuture.supplyAsync(
                            () -> provider.searchOffers(query),
                            executor
                    ).exceptionally(e -> List.of());

            futures.add(future);
        }

        CompletableFuture<Void> allFutures =
                CompletableFuture.allOf(
                        futures.toArray(new CompletableFuture<?>[0])
                );

        return allFutures.thenApply(result -> {
            List<TravelOffer> offers = new ArrayList<>();

            for (CompletableFuture<List<TravelOffer>> future : futures) {
                offers.addAll(future.join());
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
        }).join();
    }

    @Override
    public void close() {
        executor.close();
    }
}