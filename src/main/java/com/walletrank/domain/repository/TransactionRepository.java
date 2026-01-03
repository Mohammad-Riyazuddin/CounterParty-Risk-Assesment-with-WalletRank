package com.walletrank.domain.repository;

import com.walletrank.domain.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Transaction entity.
 */
@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    
    /**
     * Find all transactions by sender wallet ID.
     * @param senderId the sender wallet ID
     * @return list of transactions
     */
    List<Transaction> findBySenderId(String senderId);
    
    /**
     * Find all transactions by receiver wallet ID.
     * @param receiverId the receiver wallet ID
     * @return list of transactions
     */
    List<Transaction> findByReceiverId(String receiverId);
    
    /**
     * Find all transactions involving a specific wallet (as sender or receiver).
     * @param walletId the wallet ID
     * @return list of transactions
     */
    @Query("{ $or: [ { 'senderId': ?0 }, { 'receiverId': ?0 } ] }")
    List<Transaction> findAllTransactionsByWalletId(String walletId);
    
    /**
     * Find all completed transactions.
     * @return list of completed transactions
     */
    List<Transaction> findByStatus(Transaction.TransactionStatus status);
}

