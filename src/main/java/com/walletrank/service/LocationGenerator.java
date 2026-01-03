package com.walletrank.service;

import com.walletrank.domain.model.Wallet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Random;

/**
 * Factory component for generating random geographic locations.
 */
@Component
@Slf4j
public class LocationGenerator {
    
    private static final Random RANDOM = new Random();
    private static final double MIN_LATITUDE = -90.0;
    private static final double MAX_LATITUDE = 90.0;
    private static final double MIN_LONGITUDE = -180.0;
    private static final double MAX_LONGITUDE = 180.0;
    
    /**
     * Generates a random location for a wallet.
     * 
     * @return Wallet.Location with random coordinates
     */
    public Wallet.Location generateRandomLocation() {
        double latitude = MIN_LATITUDE + (MAX_LATITUDE - MIN_LATITUDE) * RANDOM.nextDouble();
        double longitude = MIN_LONGITUDE + (MAX_LONGITUDE - MIN_LONGITUDE) * RANDOM.nextDouble();
        
        // Round to 6 decimal places for precision
        latitude = Math.round(latitude * 1000000.0) / 1000000.0;
        longitude = Math.round(longitude * 1000000.0) / 1000000.0;
        
        log.debug("Generated location: {}, {}", latitude, longitude);
        
        return Wallet.Location.builder()
                .latitude(latitude)
                .longitude(longitude)
                .build();
    }
}

