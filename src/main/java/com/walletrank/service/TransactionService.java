package com.walletrank.service;

import com.walletrank.api.dto.TransactionCreateRequest;
import com.walletrank.domain.model.Transaction;
import com.walletrank.domain.model.Wallet;
import com.walletrank.domain.repository.TransactionRepository;
import com.walletrank.domain.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service layer for transaction operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final WalletRankCalculator walletRankCalculator;
    
    /**
     * Creates a new transaction between two wallets.
     * Validates transaction rules (e.g., sufficient balance, no overspending).
     * 
     * @param request transaction creation request
     */
    @Transactional
    public void createTransaction(TransactionCreateRequest request) {
        log.info("Creating transaction: {} -> {} (amount: {})", 
                request.getSender_id(), request.getReceiver_id(), request.getAmount());
        
        // Validate wallets exist
        Wallet sender = walletRepository.findByWalletId(request.getSender_id())
                .orElseThrow(() -> new IllegalArgumentException("Sender wallet not found: " + request.getSender_id()));
        
        Wallet receiver = walletRepository.findByWalletId(request.getReceiver_id())
                .orElseThrow(() -> new IllegalArgumentException("Receiver wallet not found: " + request.getReceiver_id()));
        
        // Validate transaction rules
        validateTransaction(sender, request.getAmount());
        
        // Create transaction
        Transaction transaction = Transaction.builder()
                .senderId(request.getSender_id())
                .receiverId(request.getReceiver_id())
                .amount(request.getAmount())
                .timestamp(LocalDateTime.now())
                .status(Transaction.TransactionStatus.PENDING)
                .build();
        
        transaction = transactionRepository.save(transaction);
        
        // Execute transaction
        executeTransaction(sender, receiver, transaction);
        
        log.info("Transaction completed successfully: {}", transaction.getId());
    }
    
    /**
     * Validates transaction before execution.
     * 
     * @param sender the sender wallet
     * @param amount the transaction amount
     * @throws IllegalArgumentException if validation fails
     */
    private void validateTransaction(Wallet sender, java.math.BigDecimal amount) {
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException(
                    String.format("Insufficient balance. Available: %s, Required: %s", 
                            sender.getBalance(), amount));
        }
        
        if (amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero");
        }
    }
    
    /**
     * Executes the transaction by updating wallet balances.
     * 
     * @param sender the sender wallet
     * @param receiver the receiver wallet
     * @param transaction the transaction to execute
     */
    private void executeTransaction(Wallet sender, Wallet receiver, Transaction transaction) {
        try {
            // Update balances
            sender.setBalance(sender.getBalance().subtract(transaction.getAmount()));
            receiver.setBalance(receiver.getBalance().add(transaction.getAmount()));
            
            // Update transaction IDs
            sender.getTransactionIds().add(transaction.getId());
            receiver.getTransactionIds().add(transaction.getId());
            
            // Save wallets
            walletRepository.save(sender);
            walletRepository.save(receiver);
            
            // Mark transaction as completed
            transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            transactionRepository.save(transaction);
            
            // Update risk scores after transaction
            updateRiskScoresAfterTransaction(sender.getWalletId(), receiver.getWalletId());
            
        } catch (Exception e) {
            log.error("Error executing transaction: {}", e.getMessage(), e);
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw new RuntimeException("Transaction execution failed", e);
        }
    }
    
    /**
     * Updates risk scores for wallets involved in the transaction.
     */
    private void updateRiskScoresAfterTransaction(String senderId, String receiverId) {
        try {
            // Calculate risk scores for both wallets
            double senderRiskScore = walletRankCalculator.calculateSingleWalletRiskScore(senderId);
            double receiverRiskScore = walletRankCalculator.calculateSingleWalletRiskScore(receiverId);
            
            // Update wallet risk scores
            Wallet sender = walletRepository.findByWalletId(senderId).orElse(null);
            Wallet receiver = walletRepository.findByWalletId(receiverId).orElse(null);
            
            if (sender != null) {
                sender.setRiskScore(senderRiskScore);
                walletRepository.save(sender);
            }
            
            if (receiver != null) {
                receiver.setRiskScore(receiverRiskScore);
                walletRepository.save(receiver);
            }
            
        } catch (Exception e) {
            log.warn("Failed to update risk scores after transaction: {}", e.getMessage());
        }
    }
}

