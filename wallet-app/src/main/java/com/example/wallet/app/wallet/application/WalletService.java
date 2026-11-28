package com.example.wallet.app.wallet.application;

import com.example.wallet.app.wallet.infra.WalletEntity;
import com.example.wallet.app.wallet.infra.WalletJpaRepository;
import com.example.wallet.domain.money.Currency;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class WalletService {
    
    private final WalletJpaRepository walletRepository;
    
    public WalletService(WalletJpaRepository walletRepository) {
        this.walletRepository = walletRepository;
    }
    
    public WalletEntity createWallet(UUID clientId, String currencyCode) {
        // Валидация валюты
        Currency currency;
        try {
            currency = Currency.valueOf(currencyCode.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid currency: " + currencyCode);
        }
        
        // Проверка, что у клиента нет кошелька с такой валютой
        if (walletRepository.findByClientIdAndCurrency(clientId, currencyCode).isPresent()) {
            throw new IllegalStateException("Wallet already exists for client " + clientId + " and currency " + currencyCode);
        }
        
        // Создаем кошелек с нулевым балансом
        WalletEntity wallet = new WalletEntity(
            UUID.randomUUID(),
            clientId,
            0L,  // Начальный баланс 0
            currencyCode
        );
        
        return walletRepository.save(wallet);
    }
    
    @Transactional(readOnly = true)
    public WalletEntity getWallet(UUID walletId) {
        return walletRepository.findById(walletId)
            .orElseThrow(() -> new IllegalArgumentException("Wallet not found: " + walletId));
    }
}
