package com.example.wallet.app.transfer.infra;

import com.example.wallet.domain.transfer.TransferStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transfers")
public class TransferEntity {
    @Id
    private UUID id;
    
    @Column(name = "source_wallet_id", nullable = false)
    private UUID sourceWalletId;
    
    @Column(name = "destination_wallet_id", nullable = false)
    private UUID destinationWalletId;
    
    @Column(name = "amount_minor", nullable = false)
    private Long amountMinor;
    
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TransferStatus status;
    
    @Column(name = "idempotency_key", nullable = false, length = 64, unique = true)
    private String idempotencyKey;
    
    @Column(name = "failure_reason")
    private String failureReason;
    
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    @Column(name = "completed_at")
    private Instant completedAt;

    protected TransferEntity() {}

    public TransferEntity(UUID id, UUID sourceWalletId, UUID destinationWalletId, 
                          Long amountMinor, String currency, String idempotencyKey) {
        this.id = id;
        this.sourceWalletId = sourceWalletId;
        this.destinationWalletId = destinationWalletId;
        this.amountMinor = amountMinor;
        this.currency = currency;
        this.status = TransferStatus.PENDING;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = Instant.now();
    }

    public void markCompleted() {
        this.status = TransferStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    public void markFailed(String reason) {
        this.status = TransferStatus.FAILED;
        this.failureReason = reason;
        this.completedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getSourceWalletId() { return sourceWalletId; }
    public UUID getDestinationWalletId() { return destinationWalletId; }
    public Long getAmountMinor() { return amountMinor; }
    public String getCurrency() { return currency; }
    public TransferStatus getStatus() { return status; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCompletedAt() { return completedAt; }
}
