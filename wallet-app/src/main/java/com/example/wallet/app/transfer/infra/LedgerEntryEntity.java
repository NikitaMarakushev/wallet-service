package com.example.wallet.app.transfer.infra;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ledger_entries")
public class LedgerEntryEntity {
    @Id
    private UUID id;
    
    @Column(name = "transfer_id", nullable = false)
    private UUID transferId;
    
    @Column(name = "wallet_id", nullable = false)
    private UUID walletId;
    
    @Column(name = "entry_type", nullable = false, length = 10)
    private String entryType;
    
    @Column(name = "amount_minor", nullable = false)
    private Long amountMinor;
    
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;
    
    @Column(name = "balance_after", nullable = false)
    private Long balanceAfter;
    
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected LedgerEntryEntity() {}

    public LedgerEntryEntity(UUID id, UUID transferId, UUID walletId, String entryType, 
                             Long amountMinor, String currency, Long balanceAfter) {
        this.id = id;
        this.transferId = transferId;
        this.walletId = walletId;
        this.entryType = entryType;
        this.amountMinor = amountMinor;
        this.currency = currency;
        this.balanceAfter = balanceAfter;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
}
