package ua.kpi.comsys.vthreads;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FlightHotelAggregatorTest {

    private final SearchQuery query = new SearchQuery(
            "KBP", "LHR", LocalDate.now().plusDays(10));

    @Test
    void threadPoolTest() {
        try (ThreadPoolAggregator aggregator =
                     new ThreadPoolAggregator()) {

            checkResult(aggregator.aggregateOffers(query));
        }
    }

    @Test
    void completableFutureTest() {
        try (CompletableFutureAggregator aggregator =
                     new CompletableFutureAggregator()) {

            checkResult(aggregator.aggregateOffers(query));
        }
    }

    @Test
    void virtualThreadTest() {
        try (VirtualThreadAggregator aggregator =
                     new VirtualThreadAggregator()) {

            checkResult(aggregator.aggregateOffers(query));
        }
    }

    @Test
    void threadPoolInvalidQueryTest() {
        try (ThreadPoolAggregator aggregator =
                     new ThreadPoolAggregator()) {

            assertThrows(IllegalArgumentException.class,
                    () -> aggregator.aggregateOffers(null));
        }
    }

    @Test
    void completableFutureInvalidQueryTest() {
        try (CompletableFutureAggregator aggregator =
                     new CompletableFutureAggregator()) {

            assertThrows(IllegalArgumentException.class,
                    () -> aggregator.aggregateOffers(null));
        }
    }

    @Test
    void virtualThreadInvalidQueryTest() {
        try (VirtualThreadAggregator aggregator =
                     new VirtualThreadAggregator()) {

            assertThrows(IllegalArgumentException.class,
                    () -> aggregator.aggregateOffers(null));
        }
    }

    @Test
    void providerTest() {
        TravelProvider provider = new TravelProvider("Booking");

        List<TravelOffer> offers;

        try {
            offers = provider.searchOffers(query);
        } catch (RuntimeException e) {
            assertEquals("Provider timeout", e.getMessage());
            return;
        }

        assertEquals(1, offers.size());
        assertEquals("Booking", offers.getFirst().providerName());

        checkOffer(offers.getFirst());
    }

    private void checkResult(AggregatedResult result) {
        assertNotNull(result);
        assertEquals(query, result.query());

        assertNotNull(result.traceId());
        assertTrue(result.traceId().startsWith("TRACE-FLIGHT-"));

        assertDoesNotThrow(() -> UUID.fromString(
                result.traceId().substring("TRACE-FLIGHT-".length())));

        assertTrue(result.executionTimeMs() >= 0);

        assertNotNull(result.offers());
        assertTrue(result.offers().size() <= 3);

        for (TravelOffer offer : result.offers()) {
            checkOffer(offer);
        }

        long uniqueProviders = result.offers().stream()
                .map(TravelOffer::providerName)
                .distinct()
                .count();

        assertEquals(result.offers().size(), uniqueProviders);
    }

    private void checkOffer(TravelOffer offer) {
        Set<String> providers = Set.of(
                "SkyScanner", "Booking", "Expedia");

        assertTrue(providers.contains(offer.providerName()));

        assertTrue(offer.price().compareTo(
                new BigDecimal("50.00")) >= 0);

        assertTrue(offer.price().compareTo(
                new BigDecimal("2500.00")) <= 0);

        assertTrue(offer.rating() >= 1.0);
        assertTrue(offer.rating() <= 5.0);

        assertNotNull(offer.details());
        assertFalse(offer.details().isBlank());
    }
}