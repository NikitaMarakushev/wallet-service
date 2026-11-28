package com.example.wallet.app.wallet.api;

import com.example.wallet.app.wallet.application.WalletService;
import com.example.wallet.app.wallet.infra.WalletEntity;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {
    
    private final WalletService walletService;
    
    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }
    
    @PostMapping
    public ResponseEntity<WalletResponse> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        WalletEntity wallet = walletService.createWallet(request.clientId(), request.currency());
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(WalletResponse.from(wallet));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<WalletResponse> getWallet(@PathVariable UUID id) {
        WalletEntity wallet = walletService.getWallet(id);
        return ResponseEntity.ok(WalletResponse.from(wallet));
    }
}
