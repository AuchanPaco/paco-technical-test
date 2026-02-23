package technical.test.api.facade;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;
import technical.test.api.mapper.AirportMapper;
import technical.test.api.mapper.FlightMapper;
import technical.test.api.record.AirportRecord;
import technical.test.api.record.FlightRecord;
import technical.test.api.representation.FlightRepresentation;
import technical.test.api.services.AirportService;
import technical.test.api.services.FlightService;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FlightFacade {
    private final FlightService flightService;
    private final AirportService airportService;
    private final FlightMapper flightMapper;
    private final AirportMapper airportMapper;


    public Flux<FlightRepresentation> getAllFlights() {
        return flightService.getAllFlights()
            .flatMap(this::convertRecord);
    }

    public Mono<FlightRepresentation> createFlight(FlightRepresentation representation) {
        FlightRecord flightRecord = flightMapper.convert(representation);
        flightRecord.setId(UUID.randomUUID());
        return flightService.createFlight(flightRecord)
            .flatMap(this::convertRecord);
    }

    public Flux<FlightRepresentation> getFlights(
        String origin,
        String destination,
        Double minPrice,
        Double maxPrice,
        Pageable pageable
    ) {
        return flightService.getFlightsByCriteria(origin, destination, minPrice, maxPrice, pageable)
            .flatMap(this::convertRecord);
    }

    public Mono<FlightRepresentation> getFlight(String id){
        return flightService.getFlight(id)
            .flatMap(this::convertRecord);
    }

    private Mono<Tuple2<AirportRecord, AirportRecord>> findAirports(String originIata, String destIata) {
        Mono<AirportRecord> origin = airportService.findByIataCode(originIata);
        Mono<AirportRecord> destination = airportService.findByIataCode(destIata);
        return Mono.zip(origin, destination);
    }

    private Mono<FlightRepresentation> convertRecord(FlightRecord flightRecord) {
        return findAirports(flightRecord.getOrigin(), flightRecord.getDestination())
            .map(tuple -> {
                AirportRecord origin = tuple.getT1();
                AirportRecord destination = tuple.getT2();

                FlightRepresentation rep = flightMapper.convert(flightRecord);
                rep.setOrigin(airportMapper.convert(origin));
                rep.setDestination(airportMapper.convert(destination));

                return rep;
            });
    }
}
