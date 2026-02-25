package technical.test.api.endpoints.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FlightFilterRequest {
    private String origin;
    private String destination;
    private Double priceMin;
    private Double priceMax;
    private String sortBy;
    @Builder.Default
    private String sortDirection = "asc";
}
