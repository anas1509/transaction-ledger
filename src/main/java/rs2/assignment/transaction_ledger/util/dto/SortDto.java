package rs2.assignment.transaction_ledger.util.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import rs2.assignment.transaction_ledger.enums.Direction;

@Schema(name = "SortDto", description = "Represents a single sort order for query results")
public record SortDto(
        @Schema(description = "Name of the field to sort by", example = "createdAt")
        String field,
        @Schema(description = "Sort direction", example = "DESC")
        Direction direction) {
}
