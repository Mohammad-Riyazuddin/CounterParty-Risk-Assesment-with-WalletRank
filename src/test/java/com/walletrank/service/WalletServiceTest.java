package com.walletrank.service;

import com.walletrank.api.dto.WalletCreateRequest;
import com.walletrank.api.mapper.WalletMapper;
import com.walletrank.domain.model.Wallet;
import com.walletrank.domain.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WalletService.
 * Demonstrates testing practices following industry standards.
 */
@ExtendWith(MockitoExtension.class)
class WalletServiceTest {
    
    @Mock
    private WalletRepository walletRepository;
    
    @Mock
    private LocationGenerator locationGenerator;
    
    @Mock
    private WalletRankCalculator walletRankCalculator;
    
    @Mock
    private WalletMapper walletMapper;
    
    @InjectMocks
    private WalletService walletService;
    
    private WalletCreateRequest walletCreateRequest;
    private Wallet.Location mockLocation;
    private Wallet savedWallet;
    
    @BeforeEach
    void setUp() {
        walletCreateRequest = new WalletCreateRequest();
        walletCreateRequest.setBalance(BigDecimal.valueOf(100));
        
        mockLocation = Wallet.Location.builder()
                .latitude(40.7128)
                .longitude(-74.0060)
                .build();
        
        savedWallet = Wallet.builder()
                .id("test-id")
                .walletId("test-wallet-id")
                .balance(BigDecimal.valueOf(100))
                .location(mockLocation)
                .riskScore(0.5)
                .build();
    }
    
    @Test
    void testCreateWallet_Success() {
        // Given
        when(locationGenerator.generateRandomLocation()).thenReturn(mockLocation);
        when(walletRepository.existsByWalletId(anyString())).thenReturn(false);
        when(walletRepository.save(any(Wallet.class))).thenReturn(savedWallet);
        
        // When
        String walletId = walletService.createWallet(walletCreateRequest);
        
        // Then
        assertNotNull(walletId);
        assertEquals("test-wallet-id", walletId);
        verify(walletRepository, times(1)).save(any(Wallet.class));
        verify(locationGenerator, times(1)).generateRandomLocation();
    }
    
    @Test
    void testGetWalletById_Success() {
        // Given
        when(walletRepository.findByWalletId("test-wallet-id")).thenReturn(Optional.of(savedWallet));
        when(walletMapper.toWalletResponse(any(Wallet.class))).thenReturn(null);
        
        // When
        walletService.getWalletById("test-wallet-id");
        
        // Then
        verify(walletRepository, times(1)).findByWalletId("test-wallet-id");
    }
    
    @Test
    void testGetWalletById_NotFound() {
        // Given
        when(walletRepository.findByWalletId("non-existent")).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            walletService.getWalletById("non-existent");
        });
    }
}

