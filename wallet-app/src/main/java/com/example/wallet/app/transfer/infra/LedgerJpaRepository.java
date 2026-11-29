package com.example.wallet.app.transfer.infra;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface LedgerJpaRepository extends JpaRepository<LedgerEntryEntity, UUID> {
}
