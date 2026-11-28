package com.example.wallet.app.wallet.infra;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "wallets")
public class WalletEntity {
    
    @Id
    private UUID id;
    
    @Column(name = "client_id", nullable = false)
    private UUID clientId;
    
    @Column(name = "balance_minor", nullable = false)
    private Long balanceMinor;
    
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;
    
    @Column(name = "status", nullable = false, length = 20)
    private String status;
    
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    @Version
    @Column(name = "version", nullable = false)
    private Long version;
    
    // Конструкторы
    protected WalletEntity() {} // Для JPA
    
    public WalletEntity(UUID id, UUID clientId, Long balanceMinor, String currency) {
        this.id = id;
        this.clientId = clientId;
        this.balanceMinor = balanceMinor;
        this.currency = currency;
        this.status = "ACTIVE";
        this.createdAt = Instant.now();
        this.version = 0L;
    }
    
    // Getters
    public UUID getId() { return id; }
    public UUID getClientId() { return clientId; }
    public Long getBalanceMinor() { return balanceMinor; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Long getVersion() { return version; }
    
    // Setters для изменения состояния
    public void setBalanceMinor(Long balanceMinor) {
        this.balanceMinor = balanceMinor;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}
