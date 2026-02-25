package technical.test.api.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import technical.test.api.endpoints.dto.FlightFilterRequest;
import technical.test.api.record.FlightRecord;
import technical.test.api.repository.FlightRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightService {
    private final FlightRepository flightRepository;
    private final ReactiveMongoTemplate mongoTemplate;

    private static final List<String> SORTABLE_FIELDS = List.of("price", "departure", "arrival");

    public Mono<FlightRecord> createFlight(FlightRecord flight) {
        return flightRepository.save(flight);
    }

    public Flux<FlightRecord> searchFlights(FlightFilterRequest filter) {
        Query query = new Query();

        if (filter.getOrigin() != null) {
            query.addCriteria(Criteria.where("origin").is(filter.getOrigin()));
        }
        if (filter.getDestination() != null) {
            query.addCriteria(Criteria.where("destination").is(filter.getDestination()));
        }
        if (filter.getPriceMin() != null && filter.getPriceMax() != null) {
            query.addCriteria(Criteria.where("price").gte(filter.getPriceMin()).lte(filter.getPriceMax()));
        } else if (filter.getPriceMin() != null) {
            query.addCriteria(Criteria.where("price").gte(filter.getPriceMin()));
        } else if (filter.getPriceMax() != null) {
            query.addCriteria(Criteria.where("price").lte(filter.getPriceMax()));
        }
        if (filter.getSortBy() != null && SORTABLE_FIELDS.contains(filter.getSortBy())) {
            Sort.Direction direction = "desc".equalsIgnoreCase(filter.getSortDirection())
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            query.with(Sort.by(direction, filter.getSortBy()));
        }

        return mongoTemplate.find(query, FlightRecord.class);
    }
}
