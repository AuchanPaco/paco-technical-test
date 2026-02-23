package technical.test.renderer.services;

import io.micrometer.common.lang.Nullable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import technical.test.renderer.clients.TechnicalApiClient;
import technical.test.renderer.viewmodels.FlightViewModel;

import java.util.UUID;

@Service
public class FlightService {
    private final TechnicalApiClient technicalApiClient;

    public FlightService(TechnicalApiClient technicalApiClient) {
        this.technicalApiClient = technicalApiClient;
    }

    public Flux<FlightViewModel> getFlights() {
        return this.technicalApiClient.getFlights();
    }

    public Flux<FlightViewModel> getFlights(
        String origin,
        String destination,
        Double minPrice,
        Double maxPrice,
        int page,
        int size,
        @Nullable String sort
    ) {
        return this.technicalApiClient.getFlights(origin,destination,minPrice,maxPrice,page,size,sort);
    }

    public Mono<FlightViewModel> createFlight(FlightViewModel flight) {
        return this.technicalApiClient.createFlight(flight);
    }

    public Mono<FlightViewModel> getFlight(String id) {
        return this.technicalApiClient.getFlight(id);
    }
}
