package rs2.assignment.transaction_ledger.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs2.assignment.transaction_ledger.dto.CreateTransactionDto;
import rs2.assignment.transaction_ledger.dto.TransactionResponseDto;
import rs2.assignment.transaction_ledger.service.TransactionService;
import rs2.assignment.transaction_ledger.util.dto.PageRequestDto;
import rs2.assignment.transaction_ledger.util.dto.PageResponseDto;

@RestController
@RequiredArgsConstructor
@RequestMapping("/transaction")
@Tag(name = "Transactions", description = "Endpoints for creating and querying transactions")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping()
    @Operation(
            summary = "Create a new transaction",
            description = "Creates a new transaction for the currently authenticated user.",
            security = @SecurityRequirement(name = "bearer-jwt"),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Transaction created successfully",
                            content = @Content(schema = @Schema(implementation = TransactionResponseDto.class))),
                    @ApiResponse(responseCode = "400", description = "Validation or business error", content = @Content),
                    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
            }
    )
    public ResponseEntity<TransactionResponseDto> createTransaction(@RequestBody CreateTransactionDto createTransactionDto, Authentication authentication) {
        return new ResponseEntity<>(transactionService.createTransaction(createTransactionDto, authentication), HttpStatus.CREATED);
    }

    @PostMapping("/getTransactionsPage")
    @Operation(
            summary = "Get paginated list of transactions",
            description = "Returns a page of transactions filtered and sorted according to the given criteria.",
            security = @SecurityRequirement(name = "bearer-jwt"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Transactions page returned successfully",
                            content = @Content(schema = @Schema(implementation = PageResponseDto.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
                    @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
            }
    )
    public ResponseEntity<PageResponseDto<TransactionResponseDto>> getTransactionsPage(@RequestBody @Valid PageRequestDto request) {
        return new ResponseEntity<>(transactionService.getTransactionsPage(request), HttpStatus.OK);
    }


}
