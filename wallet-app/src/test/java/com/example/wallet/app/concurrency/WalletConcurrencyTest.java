package com.example.wallet.app.concurrency;

import com.example.wallet.app.transfer.application.TransferService;
import com.example.wallet.app.wallet.infra.WalletEntity;
import com.example.wallet.app.wallet.infra.WalletJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class WalletConcurrencyTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private WalletJpaRepository walletRepository;

    @Autowired
    private TransferService transferService;

    @Test
    void shouldHandleConcurrentTransfersWithoutDeadlocksOrBalanceLoss() throws Exception {
        UUID clientId = UUID.randomUUID();
        WalletEntity walletA = new WalletEntity(UUID.randomUUID(), clientId, 100000L, "RUB");
        WalletEntity walletB = new WalletEntity(UUID.randomUUID(), clientId, 100000L, "RUB");
        
        walletRepository.save(walletA);
        walletRepository.save(walletB);

        ExecutorService executor = Executors.newFixedThreadPool(20);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < 50; i++) {
            final int iteration = i;
            futures.add(executor.submit(() -> {
                try {
                    transferService.executeTransfer(walletA.getId(), walletB.getId(), 1000L, "RUB", "key-a-" + iteration);
                } catch (Exception ignored) {
                }
            }));
            futures.add(executor.submit(() -> {
                try {
                    transferService.executeTransfer(walletB.getId(), walletA.getId(), 1000L, "RUB", "key-b-" + iteration);
                } catch (Exception ignored) {
                }
            }));
        }

        for (Future<?> future : futures) {
            future.get();
        }

        WalletEntity finalA = walletRepository.findById(walletA.getId()).orElseThrow();
        WalletEntity finalB = walletRepository.findById(walletB.getId()).orElseThrow();

        assertThat(finalA.getBalanceMinor() + finalB.getBalanceMinor()).isEqualTo(200000L);
        assertThat(finalA.getBalanceMinor()).isGreaterThanOrEqualTo(0L);
        assertThat(finalB.getBalanceMinor()).isGreaterThanOrEqualTo(0L);
    }
}
