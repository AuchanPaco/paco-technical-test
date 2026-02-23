package technical.test.renderer.facades;

import io.micrometer.common.lang.Nullable;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import technical.test.renderer.services.FlightService;
import technical.test.renderer.viewmodels.FlightViewModel;

import java.util.UUID;

@Component
public class FlightFacade {

    private final FlightService flightService;

    public FlightFacade(FlightService flightService) {
        this.flightService = flightService;
    }

    public Flux<FlightViewModel> getFlights() {
        return this.flightService.getFlights();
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
        return this.flightService.getFlights(origin, destination, minPrice, maxPrice, page, size, sort);
    }


    public Mono<FlightViewModel> createFlight(FlightViewModel flight) {
        return this.flightService.createFlight(flight);
    }

    public Mono<FlightViewModel> getFlight(String id){
        return this.flightService.getFlight(id);
    }
}
