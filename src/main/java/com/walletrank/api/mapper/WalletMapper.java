package com.walletrank.api.mapper;

import com.walletrank.api.dto.WalletResponse;
import com.walletrank.domain.model.Wallet;
import org.springframework.stereotype.Component;

/**
 * Mapper utility for converting Wallet entities to DTOs.
 */
@Component
public class WalletMapper {
    
    /**
     * Maps Wallet entity to WalletResponse DTO.
     * 
     * @param wallet the wallet entity
     * @return WalletResponse DTO
     */
    public WalletResponse toWalletResponse(Wallet wallet) {
        if (wallet == null) {
            return null;
        }
        
        return WalletResponse.builder()
                .id(wallet.getWalletId())
                .balance(wallet.getBalance())
                .location(wallet.getLocation() != null ? wallet.getLocation().toCoordinateString() : "0,0")
                .risk_score(wallet.getRiskScore())
                .build();
    }
}

