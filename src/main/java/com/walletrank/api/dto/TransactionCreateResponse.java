package com.walletrank.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for transaction creation response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionCreateResponse {
    private String message;
}

