package technical.test.api.endpoints;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import technical.test.api.facade.FlightFacade;
import technical.test.api.representation.FlightRepresentation;

@RestController
@RequestMapping("/flight")
@RequiredArgsConstructor
@Tag(name = "Flight", description = "Public flight operations")
public class FlightEndpoint {
    private final FlightFacade flightFacade;

    @GetMapping
    @Operation(summary = "Get all available flights")
    @ApiResponse(responseCode = "200", description = "List of flights")
    public Flux<FlightRepresentation> getAllFlights() {
        return flightFacade.getAllFlights();
    }
}
