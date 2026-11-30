package com.example.wallet.app.transfer.api;

import com.example.wallet.app.transfer.application.TransferService;
import com.example.wallet.app.transfer.infra.TransferEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfers")
@Tag(name = "Transfers", description = "P2P transfers with double-entry ledger and idempotency")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @Operation(
            summary = "Execute P2P transfer",
            description = "Wallets are locked in ascending UUID order to prevent deadlocks. Repeating a request with the same Idempotency-Key returns the original transfer without moving funds again."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transfer completed",
                    content = @Content(schema = @Schema(implementation = TransferResponse.class))),
            @ApiResponse(responseCode = "409", description = "Insufficient funds, currency mismatch or idempotency conflict"),
            @ApiResponse(responseCode = "400", description = "Validation error")
    })
    @PostMapping
    public ResponseEntity<?> createTransfer(
            @Parameter(description = "Unique request key preventing duplicate processing", example = "transfer-2026-0001")
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TransferRequest request) {

        try {
            TransferEntity transfer = transferService.executeTransfer(
                    request.sourceWalletId(),
                    request.destinationWalletId(),
                    request.amountMinor(),
                    request.currency(),
                    idempotencyKey
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(TransferResponse.from(transfer));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
        }
    }

    private record ErrorResponse(String message) {}
}
