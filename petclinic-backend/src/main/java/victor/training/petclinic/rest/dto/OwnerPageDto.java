package victor.training.petclinic.rest.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Page envelope returned by {@code GET /api/owners}: the current page of owners plus the
 * paging metadata a Material {@code mat-paginator} needs to render its controls.
 */
@Data
public class OwnerPageDto {

    @Schema(description = "The owners on this page.")
    private List<OwnerDto> content;

    @Schema(description = "Total number of owners matching the filter, across all pages.", example = "2")
    private long totalElements;

    @Schema(description = "Total number of pages.", example = "1")
    private int totalPages;

    @Schema(description = "The current page number, zero-based.", example = "0")
    private int number;

    @Schema(description = "The page size.", example = "5")
    private int size;

    public OwnerPageDto() {
    }

    public OwnerPageDto(List<OwnerDto> content, long totalElements, int totalPages, int number, int size) {
        this.content = content;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.number = number;
        this.size = size;
    }
}
