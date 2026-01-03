package com.walletrank.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain entity representing a cryptocurrency transaction.
 */
@Document(collection = "transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    
    @Id
    private String id;
    
    private String senderId;
    
    private String receiverId;
    
    private BigDecimal amount;
    
    private LocalDateTime timestamp;
    
    @Builder.Default
    private TransactionStatus status = TransactionStatus.PENDING;
    
    
    public enum TransactionStatus {
        PENDING,
        COMPLETED,
        FAILED
    }
}

