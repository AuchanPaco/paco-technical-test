package technical.test.api.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import technical.test.api.record.FlightRecord;
import technical.test.api.repository.FlightRepository;

@Service
@RequiredArgsConstructor
public class FlightService {
    private final FlightRepository flightRepository;

    public Mono<FlightRecord> createFlight(FlightRecord flight) {
        return flightRepository.save(flight);
    }

    public Flux<FlightRecord> getAllFlights() {
        return flightRepository.findAll();
    }

}
