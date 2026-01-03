package com.walletrank.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for transaction creation request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionCreateRequest {
    
    @NotBlank(message = "Sender ID is required")
    private String sender_id;
    
    @NotBlank(message = "Receiver ID is required")
    private String receiver_id;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;
}

