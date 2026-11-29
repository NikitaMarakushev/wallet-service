package com.example.wallet.app.wallet.api;

import com.example.wallet.app.wallet.infra.WalletEntity;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WalletResponse(
    UUID id,
    UUID clientId,
    String balance,
    String currency,
    String status,
    Instant createdAt
) {
    public static WalletResponse from(WalletEntity entity) {
        BigDecimal balance = BigDecimal.valueOf(entity.getBalanceMinor())
            .movePointLeft(2);
        
        return new WalletResponse(
            entity.getId(),
            entity.getClientId(),
            balance.toPlainString(),
            entity.getCurrency(),
            entity.getStatus(),
            entity.getCreatedAt()
        );
    }
}
