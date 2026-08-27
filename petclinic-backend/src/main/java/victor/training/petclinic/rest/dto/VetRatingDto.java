package victor.training.petclinic.rest.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VetRatingDto {

    @Min(0)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1", description = "The ID of the rating.",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    @NotNull
    @Min(1)
    @Max(5)
    @Schema(example = "5", description = "The star rating, from 1 to 5.")
    private Integer stars;

    @Size(max = 2000)
    @Schema(example = "Great with anxious dogs.", description = "Free-text feedback for the vet.")
    private String text;

    @NotNull
    @Size(min = 1, max = 60)
    @Schema(example = "Betty Davis", description = "Name of the reviewer.")
    private String authorName;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "When the rating was submitted (server-populated).")
    private LocalDateTime createdDate;
}
