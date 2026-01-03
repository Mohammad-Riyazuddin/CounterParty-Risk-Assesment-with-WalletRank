package com.walletrank.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for wallet creation response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletCreateResponse {
    private String message;
    private String wallet_id;
}

