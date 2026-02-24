package technical.test.api.endpoints;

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
public class FlightAdminEndpoint {

    private final FlightFacade flightFacade;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FlightRepresentation> create(@Valid @RequestBody CreateFlightRequest request) {
        return flightFacade.createFlight(request);
    }
}