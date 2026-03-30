package rs2.assignment.transaction_ledger.util.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import rs2.assignment.transaction_ledger.enums.Operator;

@Schema(name = "FilterDto", description = "Represents a single filter condition for querying data")
public record FilterDto(
        @NotNull
        @Schema(description = "Name of the field to filter on", example = "amount")
        String field,

        @NotNull
        @Schema(description = "Comparison operator to apply", example = "GT")
        Operator operator,

        @Schema(description = "Filter value as string; will be converted to the appropriate type based on the field", example = "100.00")
        String value
) {
}
