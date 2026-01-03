package com.walletrank.domain.repository;

import com.walletrank.domain.model.Wallet;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Wallet entity.
 */
@Repository
public interface WalletRepository extends MongoRepository<Wallet, String> {
    
    /**
     * Find wallet by walletId.
     * @param walletId the unique wallet identifier
     * @return Optional containing the wallet if found
     */
    Optional<Wallet> findByWalletId(String walletId);
    
    /**
     * Check if wallet exists by walletId.
     * @param walletId the unique wallet identifier
     * @return true if wallet exists, false otherwise
     */
    boolean existsByWalletId(String walletId);
}

