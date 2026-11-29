package com.example.wallet.app.transfer.api;

import com.example.wallet.app.transfer.infra.TransferEntity;
import com.example.wallet.domain.transfer.TransferStatus;
import java.util.UUID;

public record TransferResponse(
    UUID id,
    UUID sourceWalletId,
    UUID destinationWalletId,
    Long amountMinor,
    String currency,
    TransferStatus status
) {
    public static TransferResponse from(TransferEntity entity) {
        return new TransferResponse(
            entity.getId(),
            entity.getSourceWalletId(),
            entity.getDestinationWalletId(),
            entity.getAmountMinor(),
            entity.getCurrency(),
            entity.getStatus()
        );
    }
}
