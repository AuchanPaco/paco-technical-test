package technical.test.renderer.viewmodels;

import lombok.Data;

@Data
public class CreateFlightForm {
    private String originIata;
    private String destinationIata;
    private String departure;
    private String arrival;
    private Double price;
    private String image;
}
