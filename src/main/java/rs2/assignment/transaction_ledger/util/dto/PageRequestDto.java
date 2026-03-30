package rs2.assignment.transaction_ledger.util.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;

import java.util.List;

@Schema(name = "PageRequestDto", description = "Generic request structure for paginated, sortable and filterable queries")
public record PageRequestDto(
        @Min(0)
        @Schema(description = "Zero-based page index", example = "0")
        int page,

        @Min(1)
        @Schema(description = "Number of elements per page", example = "20")
        int size,

        @Schema(description = "List of filter conditions to apply to the query")
        List<FilterDto> filters,

        @Schema(description = "Sorting instructions to apply to the query result")
        List<SortDto> sorts
) {
}
