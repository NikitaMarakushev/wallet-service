package com.example.wallet.app.transfer.api;

import com.example.wallet.app.transfer.application.TransferService;
import com.example.wallet.app.transfer.infra.TransferEntity;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<?> createTransfer(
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
