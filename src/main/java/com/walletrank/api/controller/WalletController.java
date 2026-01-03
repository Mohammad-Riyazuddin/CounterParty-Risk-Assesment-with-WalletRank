package com.walletrank.api.controller;

import com.walletrank.api.dto.WalletCreateRequest;
import com.walletrank.api.dto.WalletCreateResponse;
import com.walletrank.api.dto.WalletResponse;
import com.walletrank.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class WalletController {
    
    private final WalletService walletService;
    
    /**
     * Creates a new wallet.
     * POST /wallets
     * 
     * @param request wallet creation request
     * @return wallet creation response
     */
    @PostMapping
    public ResponseEntity<WalletCreateResponse> createWallet(@Valid @RequestBody WalletCreateRequest request) {
        log.info("Received request to create wallet with balance: {}", request.getBalance());
        
        String walletId = walletService.createWallet(request);
        
        WalletCreateResponse response = WalletCreateResponse.builder()
                .message("Wallet created")
                .wallet_id(walletId)
                .build();
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Retrieves wallet details by ID.
     * GET /wallets/:id
     * 
     * @param id wallet ID
     * @return wallet response
     */
    @GetMapping("/{id}")
    public ResponseEntity<WalletResponse> getWalletById(@PathVariable String id) {
        log.info("Received request to get wallet with ID: {}", id);
        
        WalletResponse response = walletService.getWalletById(id);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Retrieves all wallets.
     * GET /wallets
     * 
     * @return list of wallet responses
     */
    @GetMapping
    public ResponseEntity<List<WalletResponse>> getAllWallets() {
        log.info("Received request to get all wallets");
        
        List<WalletResponse> wallets = walletService.getAllWallets();
        
        return ResponseEntity.ok(wallets);
    }
}

