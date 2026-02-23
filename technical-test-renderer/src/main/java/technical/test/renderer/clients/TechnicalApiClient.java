package technical.test.renderer.clients;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import technical.test.renderer.properties.TechnicalApiProperties;
import technical.test.renderer.viewmodels.FlightViewModel;



@Component
@Slf4j
public class TechnicalApiClient {

    private final TechnicalApiProperties technicalApiProperties;
    private final WebClient webClient;

    public TechnicalApiClient(TechnicalApiProperties technicalApiProperties, final WebClient.Builder webClientBuilder) {
        this.technicalApiProperties = technicalApiProperties;
        this.webClient = webClientBuilder.build();
    }

    public Flux<FlightViewModel> getFlights() {
        return webClient
                .get()
                .uri(technicalApiProperties.getUrl() + technicalApiProperties.getFlightPath())
                .retrieve()
                .bodyToFlux(FlightViewModel.class);
    }


    public Flux<FlightViewModel> getFlights(
        String origin,
        String destination,
        Double minPrice,
        Double maxPrice,
        int page,
        int size,
        String sort
    ) {
        WebClient client = WebClient.builder()
            .baseUrl(technicalApiProperties.getUrl())
            .build();

        return client.get()
            .uri(uriBuilder -> {
                var b = uriBuilder
                    .path(technicalApiProperties.getFlightPath() + "/search")
                    .queryParam("page", page)
                    .queryParam("size", size);

                if (origin != null && !origin.isBlank()) b.queryParam("origin", origin);
                if (destination != null && !destination.isBlank()) b.queryParam("destination", destination); // <-- ne pas envoyer si vide
                if (minPrice != null) b.queryParam("minPrice", minPrice);
                if (maxPrice != null) b.queryParam("maxPrice", maxPrice);
                if (sort != null && !sort.isBlank()) b.queryParam("sort", sort);

                return b.build();
            })
            .retrieve()
            .bodyToFlux(FlightViewModel.class);
    }

    public Mono<FlightViewModel> createFlight(FlightViewModel flight) {
        return webClient.post()
            .uri(technicalApiProperties.getUrl() + technicalApiProperties.getFlightPath())
            .bodyValue(flight)
            .retrieve()
            .bodyToMono(FlightViewModel.class);
    }

    public Mono<FlightViewModel> getFlight(String id) {
        return webClient
            .get()
            .uri(technicalApiProperties.getUrl()
                + technicalApiProperties.getFlightPath()
                + "/" + id)
            .retrieve()
            .bodyToMono(FlightViewModel.class);
    }
}
