package technical.test.api.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import technical.test.api.record.FlightRecord;


@Repository
@RequiredArgsConstructor
public class FlightRepositoryCustomImpl implements FlightRepositoryCustom{

    private final ReactiveMongoTemplate mongoTemplate;


    @Override
    public Flux<FlightRecord> findByCriteria(
        String origin,
        String destination,
        Double minPrice,
        Double maxPrice,
        Pageable pageable
    ) {
        Query query = new Query();

        Criteria priceCriteria = null;

        if (minPrice != null && maxPrice != null) {
            priceCriteria = Criteria.where("price").gte(minPrice).lte(maxPrice);
        } else if (minPrice != null) {
            priceCriteria = Criteria.where("price").gte(minPrice);
        } else if (maxPrice != null) {
            priceCriteria = Criteria.where("price").lte(maxPrice);
        }

        if (priceCriteria != null) {
            query.addCriteria(priceCriteria);
        }

        if (origin != null) query.addCriteria(Criteria.where("origin").is(origin));
        if (destination != null) query.addCriteria(Criteria.where("destination").is(destination));

        query.with(pageable);
        return mongoTemplate.find(query, FlightRecord.class);
    }

}
