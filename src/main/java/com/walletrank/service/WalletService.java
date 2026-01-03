package com.walletrank.service;

import com.walletrank.api.dto.WalletCreateRequest;
import com.walletrank.api.dto.WalletResponse;
import com.walletrank.api.mapper.WalletMapper;
import com.walletrank.domain.model.Wallet;
import com.walletrank.domain.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service layer for wallet operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WalletService {
    
    private final WalletRepository walletRepository;
    private final LocationGenerator locationGenerator;
    private final WalletRankCalculator walletRankCalculator;
    private final WalletMapper walletMapper;
    
    /**
     * Creates a new wallet with random location.
     * 
     * @param request wallet creation request
     * @return the created wallet ID
     */
    @Transactional
    public String createWallet(WalletCreateRequest request) {
        log.info("Creating new wallet with balance: {}", request.getBalance());
        
        String walletId = generateUniqueWalletId();
        Wallet.Location location = locationGenerator.generateRandomLocation();
        
        Wallet wallet = Wallet.builder()
                .walletId(walletId)
                .balance(request.getBalance())
                .location(location)
                .riskScore(0.5) // Initial risk score
                .build();
        
        Wallet savedWallet = walletRepository.save(wallet);
        log.info("Wallet created successfully with ID: {}", savedWallet.getWalletId());
        
        return savedWallet.getWalletId();
    }
    
    /**
     * Retrieves wallet details by wallet ID.
     * 
     * @param walletId the wallet ID
     * @return wallet response DTO
     */
    public WalletResponse getWalletById(String walletId) {
        log.debug("Fetching wallet with ID: {}", walletId);
        
        Wallet wallet = walletRepository.findByWalletId(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found: " + walletId));
        
        // Update risk score if needed
        double currentRiskScore = wallet.getRiskScore() != null ? wallet.getRiskScore() : 0.5;
        wallet.setRiskScore(currentRiskScore);
        walletRepository.save(wallet);
        
        return mapToWalletResponse(wallet);
    }
    
    /**
     * Retrieves all wallets.
     * 
     * @return list of wallet response DTOs
     */
    public List<WalletResponse> getAllWallets() {
        log.debug("Fetching all wallets");
        
        List<Wallet> wallets = walletRepository.findAll();
        
        // Update risk scores for all wallets
        updateAllWalletRiskScores();
        
        return wallets.stream()
                .map(this::mapToWalletResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates risk scores for all wallets using WalletRank algorithm.
     */
    @Transactional
    public void updateAllWalletRiskScores() {
        log.debug("Updating risk scores for all wallets");
        
        Map<String, Double> riskScores = walletRankCalculator.calculateWalletRank();
        
        List<Wallet> wallets = walletRepository.findAll();
        for (Wallet wallet : wallets) {
            Double newRiskScore = riskScores.getOrDefault(wallet.getWalletId(), wallet.getRiskScore());
            if (newRiskScore != null && !newRiskScore.equals(wallet.getRiskScore())) {
                wallet.setRiskScore(newRiskScore);
                walletRepository.save(wallet);
            }
        }
        
        log.debug("Risk scores updated for {} wallets", wallets.size());
    }
    
    /**
     * Maps Wallet entity to WalletResponse DTO.
     */
    private WalletResponse mapToWalletResponse(Wallet wallet) {
        return walletMapper.toWalletResponse(wallet);
    }
    
    /**
     * Generates a unique wallet ID.
     */
    private String generateUniqueWalletId() {
        String walletId;
        do {
            walletId = UUID.randomUUID().toString();
        } while (walletRepository.existsByWalletId(walletId));
        
        return walletId;
    }
    
    /**
     * Gets wallet entity by ID (for internal use).
     */
    public Wallet getWalletEntityById(String walletId) {
        return walletRepository.findByWalletId(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found: " + walletId));
    }
}

