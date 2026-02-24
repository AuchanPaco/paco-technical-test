package technical.test.renderer.clients;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import technical.test.renderer.properties.TechnicalApiProperties;
import technical.test.renderer.viewmodels.AirportViewModel;
import technical.test.renderer.viewmodels.CreateFlightForm;
import technical.test.renderer.viewmodels.FlightViewModel;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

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

    public Mono<FlightViewModel> createFlight(CreateFlightForm form) {
        return webClient
                .post()
                .uri(technicalApiProperties.getUrl() + technicalApiProperties.getAdminFlightPath())
                .bodyValue(form)
                .retrieve()
                .bodyToMono(FlightViewModel.class)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    String message = extractErrorMessage(ex);
                    return Mono.error(new RuntimeException(message));
                });
    }

    private String extractErrorMessage(WebClientResponseException ex) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(ex.getResponseBodyAsString());
            if (root.has("message")) {
                return root.get("message").asText();
            }
            if (root.has("details")) {
                JsonNode details = root.get("details");
                StringBuilder sb = new StringBuilder();
                details.fields().forEachRemaining(entry ->
                        sb.append(entry.getKey()).append(": ").append(entry.getValue().asText()).append(". "));
                return sb.toString().trim();
            }
        } catch (Exception ignored) {
            log.warn("Could not parse API error response", ignored);
        }
        return "Erreur lors de la création du vol (HTTP " + ex.getStatusCode().value() + ")";
    }
}
