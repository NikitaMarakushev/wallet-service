package com.example.wallet.app.transfer.application;

import com.example.wallet.app.transfer.infra.LedgerEntryEntity;
import com.example.wallet.app.transfer.infra.LedgerJpaRepository;
import com.example.wallet.app.transfer.infra.TransferEntity;
import com.example.wallet.app.transfer.infra.TransferJpaRepository;
import com.example.wallet.app.wallet.infra.WalletEntity;
import com.example.wallet.app.wallet.infra.WalletJpaRepository;
import com.example.wallet.domain.money.Currency;
import com.example.wallet.domain.money.CurrencyMismatchException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TransferService {

    private final WalletJpaRepository walletRepository;
    private final TransferJpaRepository transferRepository;
    private final LedgerJpaRepository ledgerRepository;

    public TransferService(WalletJpaRepository walletRepository, 
                           TransferJpaRepository transferRepository,
                           LedgerJpaRepository ledgerRepository) {
        this.walletRepository = walletRepository;
        this.transferRepository = transferRepository;
        this.ledgerRepository = ledgerRepository;
    }

    @Transactional
    public TransferEntity executeTransfer(UUID sourceId, UUID destId, long amountMinor, String currency, String idempotencyKey) {
        var existingTransfer = transferRepository.findByIdempotencyKey(idempotencyKey);
        if (existingTransfer.isPresent()) {
            TransferEntity completed = existingTransfer.get();
            if (completed.getStatus() == com.example.wallet.domain.transfer.TransferStatus.COMPLETED) {
                return completed;
            }
            throw new IllegalStateException("Transfer with this idempotency key is still processing or failed");
        }

        UUID firstLockId = sourceId.compareTo(destId) < 0 ? sourceId : destId;
        UUID secondLockId = sourceId.compareTo(destId) < 0 ? destId : sourceId;

        WalletEntity sourceWallet = walletRepository.findByIdForUpdate(firstLockId)
                .orElseThrow(() -> new IllegalArgumentException("Source wallet not found"));
        WalletEntity destWallet = walletRepository.findByIdForUpdate(secondLockId)
                .orElseThrow(() -> new IllegalArgumentException("Destination wallet not found"));

        WalletEntity actualSource = sourceWallet.getId().equals(sourceId) ? sourceWallet : destWallet;
        WalletEntity actualDest = sourceWallet.getId().equals(sourceId) ? destWallet : sourceWallet;

        if (!actualSource.getCurrency().equals(currency) || !actualDest.getCurrency().equals(currency)) {
            throw new CurrencyMismatchException(Currency.valueOf(currency), Currency.valueOf(actualSource.getCurrency()));
        }

        if (actualSource.getBalanceMinor() < amountMinor) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        actualSource.setBalanceMinor(actualSource.getBalanceMinor() - amountMinor);
        actualDest.setBalanceMinor(actualDest.getBalanceMinor() + amountMinor);

        TransferEntity transfer = new TransferEntity(
                UUID.randomUUID(), sourceId, destId, amountMinor, currency, idempotencyKey
        );
        transfer.markCompleted();

        transferRepository.save(transfer);

        ledgerRepository.save(new LedgerEntryEntity(
                UUID.randomUUID(), transfer.getId(), actualSource.getId(), "DEBIT", 
                amountMinor, currency, actualSource.getBalanceMinor()
        ));
        ledgerRepository.save(new LedgerEntryEntity(
                UUID.randomUUID(), transfer.getId(), actualDest.getId(), "CREDIT", 
                amountMinor, currency, actualDest.getBalanceMinor()
        ));
        
        return transfer;
    }
}
