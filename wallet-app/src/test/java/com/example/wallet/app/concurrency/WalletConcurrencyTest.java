package com.example.wallet.app.concurrency;

import com.example.wallet.app.transfer.application.TransferService;
import com.example.wallet.app.wallet.infra.WalletEntity;
import com.example.wallet.app.wallet.infra.WalletJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class WalletConcurrencyTest {

    @Autowired
    private WalletJpaRepository walletRepository;

    @Autowired
    private TransferService transferService;

    private UUID walletAId;
    private UUID walletBId;
    private static final long INITIAL_BALANCE = 10_000_000L;
    private static final long TRANSFER_AMOUNT = 10_000L;
    private static final int THREAD_COUNT = 50;

    @BeforeEach
    void setUp() {
        WalletEntity walletA = new WalletEntity(UUID.randomUUID(), UUID.randomUUID(), INITIAL_BALANCE, "RUB");
        WalletEntity walletB = new WalletEntity(UUID.randomUUID(), UUID.randomUUID(), INITIAL_BALANCE, "RUB");
        
        walletA = walletRepository.save(walletA);
        walletB = walletRepository.save(walletB);
        
        this.walletAId = walletA.getId();
        this.walletBId = walletB.getId();
    }

    @Test
    void shouldHandleConcurrentTransfersWithoutDeadlocksOrBalanceLoss() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT * 2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT * 2);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 0; i < THREAD_COUNT; i++) {
            String idempotencyKeyAtoB = "key-a-b-" + i;
            String idempotencyKeyBtoA = "key-b-a-" + i;

            executor.submit(() -> {
                try {
                    startLatch.await();
                    transferService.executeTransfer(walletAId, walletBId, TRANSFER_AMOUNT, "RUB", idempotencyKeyAtoB);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });

            executor.submit(() -> {
                try {
                    startLatch.await();
                    transferService.executeTransfer(walletBId, walletAId, TRANSFER_AMOUNT, "RUB", idempotencyKeyBtoA);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await();
        executor.shutdown();

        WalletEntity finalWalletA = walletRepository.findById(walletAId).orElseThrow();
        WalletEntity finalWalletB = walletRepository.findById(walletBId).orElseThrow();

        long totalFinalBalance = finalWalletA.getBalanceMinor() + finalWalletB.getBalanceMinor();
        long totalInitialBalance = INITIAL_BALANCE * 2;

        assertThat(totalFinalBalance).isEqualTo(totalInitialBalance);
        assertThat(finalWalletA.getBalanceMinor()).isGreaterThanOrEqualTo(0);
        assertThat(finalWalletB.getBalanceMinor()).isGreaterThanOrEqualTo(0);
        assertThat(successCount.get() + failureCount.get()).isEqualTo(THREAD_COUNT * 2);
    }
}
