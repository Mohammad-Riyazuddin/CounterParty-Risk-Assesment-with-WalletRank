package com.walletrank.api.controller;

import com.walletrank.api.dto.TransactionCreateRequest;
import com.walletrank.api.dto.TransactionCreateResponse;
import com.walletrank.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class TransactionController {
    
    private final TransactionService transactionService;
    
    /**
     * Creates a new transaction.
     * POST /transactions
     * 
     * @param request transaction creation request
     * @return transaction creation response
     */
    @PostMapping
    public ResponseEntity<TransactionCreateResponse> createTransaction(
            @Valid @RequestBody TransactionCreateRequest request) {
        log.info("Received request to create transaction: {} -> {} (amount: {})", 
                request.getSender_id(), request.getReceiver_id(), request.getAmount());
        
        transactionService.createTransaction(request);
        
        TransactionCreateResponse response = TransactionCreateResponse.builder()
                .message("Transaction successful")
                .build();
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

