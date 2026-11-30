package ua.kpi.comsys.vthreads;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TravelProvider {

    private final String name;

    public TravelProvider(String name) {
        this.name = name;
    }

    public List<TravelOffer> searchOffers(SearchQuery query) {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        try {
            Thread.sleep(random.nextInt(200, 801));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Роботу провайдера перервано", e);
        }

        if (random.nextDouble() < 0.15) {
            throw new RuntimeException("Provider timeout");
        }

        BigDecimal price = BigDecimal.valueOf(
                random.nextInt(5000, 250001), 2);

        double rating = random.nextInt(10, 51) / 10.0;

        TravelOffer offer = new TravelOffer(
                name,
                price,
                rating,
                query.origin() + " - " + query.destination()
        );

        return List.of(offer);
    }
}