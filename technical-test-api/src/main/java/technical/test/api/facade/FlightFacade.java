package technical.test.api.facade;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import technical.test.api.endpoints.dto.CreateFlightRequest;
import technical.test.api.endpoints.dto.FlightFilterRequest;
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

    public Flux<FlightRepresentation> getAllFlights(FlightFilterRequest filter) {
        return flightService.searchFlights(filter)
                .flatMapSequential(flightRecord -> airportService.findByIataCode(flightRecord.getOrigin())
                        .zipWith(airportService.findByIataCode(flightRecord.getDestination()))
                        .flatMap(tuple -> {
                            AirportRecord origin = tuple.getT1();
                            AirportRecord destination = tuple.getT2();
                            FlightRepresentation flightRepresentation = this.flightMapper.convert(flightRecord);
                            flightRepresentation.setOrigin(this.airportMapper.convert(origin));
                            flightRepresentation.setDestination(this.airportMapper.convert(destination));
                            return Mono.just(flightRepresentation);
                        }));
    }

    public Mono<FlightRepresentation> createFlight(CreateFlightRequest req) {
        String origin = req.getOriginIata().toUpperCase();
        String destination = req.getDestinationIata().toUpperCase();

        if (origin.equals(destination)) {
            return Mono.error(new IllegalArgumentException("origin and destination must be different"));
        }
        if (req.getArrival().isBefore(req.getDeparture())) {
            return Mono.error(new IllegalArgumentException("arrival must be after departure"));
        }

        Mono<AirportRecord> originMono = airportService.findByIataCode(origin)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Unknown origin iata=" + origin)));

        Mono<AirportRecord> destMono = airportService.findByIataCode(destination)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Unknown destination iata=" + destination)));

        return Mono.zip(originMono, destMono)
                .flatMap(tuple -> {
                    FlightRecord toSave = FlightRecord.builder()
                            .id(UUID.randomUUID())
                            .origin(origin)
                            .destination(destination)
                            .departure(req.getDeparture())
                            .arrival(req.getArrival())
                            .price(req.getPrice())
                            .image(req.getImage())
                            .build();

                    return flightService.createFlight(toSave)
                            .map(saved -> {
                                FlightRepresentation fr = flightMapper.convert(saved);
                                fr.setOrigin(airportMapper.convert(tuple.getT1()));
                                fr.setDestination(airportMapper.convert(tuple.getT2()));
                                return fr;
                            });
                });
    }
}
