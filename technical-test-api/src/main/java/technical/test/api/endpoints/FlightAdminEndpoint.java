package technical.test.api.endpoints;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import technical.test.api.endpoints.dto.CreateFlightRequest;
import technical.test.api.facade.FlightFacade;
import technical.test.api.representation.FlightRepresentation;

@RestController
@RequestMapping("/admin/flight")
@RequiredArgsConstructor
@Tag(name = "Flight Admin", description = "Admin operations for flight management")
public class FlightAdminEndpoint {

    private final FlightFacade flightFacade;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new flight")
    @ApiResponse(responseCode = "201", description = "Flight created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    public Mono<FlightRepresentation> create(@Valid @RequestBody CreateFlightRequest request) {
        return flightFacade.createFlight(request);
    }
}