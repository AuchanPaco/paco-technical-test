package technical.test.api.endpoints.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateFlightRequest {
    @NotBlank
    @Pattern(regexp = "^[A-Za-z]{3}$", message = "originIata must be 3 letters")
    private String originIata;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z]{3}$", message = "destinationIata must be 3 letters")
    private String destinationIata;

    @NotNull
    private LocalDateTime departure;

    @NotNull
    private LocalDateTime arrival;

    @NotNull
    @Positive
    private Double price;

    @NotBlank
    @Pattern(regexp = "^https?://.+$", message = "image must be a valid URL")
    private String image;
}