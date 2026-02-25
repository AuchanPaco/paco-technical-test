package technical.test.api.endpoints;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import technical.test.api.endpoints.dto.FlightFilterRequest;
import technical.test.api.facade.FlightFacade;
import technical.test.api.representation.FlightRepresentation;

@RestController
@RequestMapping("/flight")
@RequiredArgsConstructor
@Tag(name = "Flight", description = "Public flight operations")
public class FlightEndpoint {
    private final FlightFacade flightFacade;

    @GetMapping
    @Operation(summary = "Get all available flights with optional filters and sorting")
    @ApiResponse(responseCode = "200", description = "List of flights")
    public Flux<FlightRepresentation> getAllFlights(
            @Parameter(description = "Origin airport IATA code") @RequestParam(required = false) String origin,
            @Parameter(description = "Destination airport IATA code") @RequestParam(required = false) String destination,
            @Parameter(description = "Minimum price") @RequestParam(required = false) Double priceMin,
            @Parameter(description = "Maximum price") @RequestParam(required = false) Double priceMax,
            @Parameter(description = "Sort field: price, departure, arrival") @RequestParam(required = false) String sortBy,
            @Parameter(description = "Sort direction: asc or desc") @RequestParam(defaultValue = "asc") String sortDirection) {

        FlightFilterRequest filter = FlightFilterRequest.builder()
                .origin(origin != null ? origin.toUpperCase() : null)
                .destination(destination != null ? destination.toUpperCase() : null)
                .priceMin(priceMin)
                .priceMax(priceMax)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        return flightFacade.getAllFlights(filter);
    }
}
