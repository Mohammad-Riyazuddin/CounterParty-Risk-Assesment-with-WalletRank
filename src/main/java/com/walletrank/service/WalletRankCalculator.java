package com.walletrank.service;

import com.walletrank.domain.model.Transaction;
import com.walletrank.domain.model.Wallet;
import com.walletrank.domain.repository.TransactionRepository;
import com.walletrank.domain.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for calculating WalletRank risk scores.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class WalletRankCalculator {
    
    private static final double DAMPING_FACTOR = 0.85;
    private static final double CONVERGENCE_THRESHOLD = 0.0001;
    private static final int MAX_ITERATIONS = 100;
    private static final double INITIAL_RISK_SCORE = 0.5;
    
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    
    /**
     * Calculates WalletRank for all wallets using PageRank-inspired algorithm.
     * 
     * @return Map of wallet IDs to their risk scores
     */
    public Map<String, Double> calculateWalletRank() {
        log.debug("Starting WalletRank calculation");
        
        List<Wallet> allWallets = walletRepository.findAll();
        if (allWallets.isEmpty()) {
            return Collections.emptyMap();
        }
        
        // Build transaction graph
        Map<String, List<String>> transactionGraph = buildTransactionGraph(allWallets);
        
        // Initialize risk scores
        Map<String, Double> riskScores = initializeRiskScores(allWallets);
        
        // Iterate until convergence
        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            Map<String, Double> newRiskScores = new HashMap<>();
            boolean converged = true;
            
            for (Wallet wallet : allWallets) {
                double newScore = calculateWalletRiskScore(wallet.getWalletId(), riskScores, transactionGraph);
                newRiskScores.put(wallet.getWalletId(), newScore);
                
                // Check convergence
                double oldScore = riskScores.getOrDefault(wallet.getWalletId(), INITIAL_RISK_SCORE);
                if (Math.abs(newScore - oldScore) > CONVERGENCE_THRESHOLD) {
                    converged = false;
                }
            }
            
            riskScores = newRiskScores;
            
            if (converged) {
                log.debug("WalletRank converged after {} iterations", iteration + 1);
                break;
            }
        }
        
        log.debug("WalletRank calculation completed");
        return riskScores;
    }
    
    /**
     * Calculates risk score for a single wallet.
     */
    private double calculateWalletRiskScore(String walletId, 
                                           Map<String, Double> currentScores,
                                           Map<String, List<String>> transactionGraph) {
        double baseScore = (1 - DAMPING_FACTOR) * INITIAL_RISK_SCORE;
        double incomingScore = 0.0;
        
        // Find wallets that sent money to this wallet
        List<String> incomingWallets = findIncomingWallets(walletId);
        
        for (String senderId : incomingWallets) {
            List<String> outgoingWallets = transactionGraph.getOrDefault(senderId, Collections.emptyList());
            if (!outgoingWallets.isEmpty()) {
                double senderScore = currentScores.getOrDefault(senderId, INITIAL_RISK_SCORE);
                incomingScore += senderScore / outgoingWallets.size();
            }
        }
        
        return roundToDecimalPlaces(baseScore + DAMPING_FACTOR * incomingScore, 4);
    }
    
    /**
     * Builds a transaction graph mapping sender wallets to their receivers.
     */
    private Map<String, List<String>> buildTransactionGraph(List<Wallet> wallets) {
        Map<String, List<String>> graph = new HashMap<>();
        
        List<Transaction> completedTransactions = transactionRepository.findByStatus(Transaction.TransactionStatus.COMPLETED);
        
        for (Transaction transaction : completedTransactions) {
            graph.computeIfAbsent(transaction.getSenderId(), k -> new ArrayList<>())
                 .add(transaction.getReceiverId());
        }
        
        return graph;
    }
    
    /**
     * Finds wallets that sent money to the given wallet.
     */
    private List<String> findIncomingWallets(String walletId) {
        return transactionRepository.findByReceiverId(walletId).stream()
                .filter(t -> t.getStatus() == Transaction.TransactionStatus.COMPLETED)
                .map(Transaction::getSenderId)
                .distinct()
                .collect(Collectors.toList());
    }
    
    /**
     * Initializes risk scores for all wallets.
     */
    private Map<String, Double> initializeRiskScores(List<Wallet> wallets) {
        Map<String, Double> scores = new HashMap<>();
        for (Wallet wallet : wallets) {
            scores.put(wallet.getWalletId(), 
                      wallet.getRiskScore() != null ? wallet.getRiskScore() : INITIAL_RISK_SCORE);
        }
        return scores;
    }
    
    /**
     * Rounds a double to specified decimal places.
     */
    private double roundToDecimalPlaces(double value, int decimalPlaces) {
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(decimalPlaces, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
    
    /**
     * Updates risk score for a single wallet based on its transaction history.
     */
    public double calculateSingleWalletRiskScore(String walletId) {
        Wallet wallet = walletRepository.findByWalletId(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found: " + walletId));
        
        // Get all transactions involving this wallet
        List<Transaction> transactions = transactionRepository.findAllTransactionsByWalletId(walletId);
        
        if (transactions.isEmpty()) {
            return INITIAL_RISK_SCORE;
        }
        
        // Calculate risk based on transaction patterns
        long transactionCount = transactions.size();
        long highValueTransactionCount = transactions.stream()
                .filter(t -> t.getAmount().compareTo(BigDecimal.valueOf(1000)) > 0)
                .count();
        
        // Risk increases with transaction volume and high-value transactions
        double volumeRisk = Math.min(transactionCount / 100.0, 1.0);
        double valueRisk = Math.min(highValueTransactionCount / 10.0, 1.0);
        
        double calculatedRisk = (volumeRisk * 0.4 + valueRisk * 0.6) * 0.5 + INITIAL_RISK_SCORE * 0.5;
        
        return roundToDecimalPlaces(Math.min(calculatedRisk, 1.0), 4);
    }
}

