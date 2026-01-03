package com.walletrank.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Domain entity representing a cryptocurrency wallet.
 */
@Document(collection = "wallets")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Wallet {
    
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String walletId;
    
    private BigDecimal balance;
    
    private Location location;
    
    private Double riskScore;
    
    @Builder.Default
    private List<String> transactionIds = new ArrayList<>();
    
    /**
     * Nested class for wallet location coordinates.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {
        private Double latitude;
        private Double longitude;
        
        public String toCoordinateString() {
            return latitude + "," + longitude;
        }
    }
}

