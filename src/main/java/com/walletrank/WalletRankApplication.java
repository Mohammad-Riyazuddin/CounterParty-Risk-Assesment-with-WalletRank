package com.walletrank;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

import java.io.File;


@SpringBootApplication
@EnableMongoAuditing
public class WalletRankApplication {
    
    static {
        // Load .env file before Spring Boot initializes
        // This ensures environment variables are available when Spring Boot reads application.yml
        loadEnvFile();
    }
    
    public static void main(String[] args) {
        SpringApplication.run(WalletRankApplication.class, args);
    }
    
    /**
     * Loads environment variables from .env file if it exists.
     * Sets them as system properties so Spring Boot can read them via ${MONGO_URI} syntax.
     */
    private static void loadEnvFile() {
        File envFile = new File(".env");
        if (envFile.exists()) {
            try {
                Dotenv dotenv = Dotenv.configure()
                        .directory(".")
                        .ignoreIfMissing()
                        .load();
                
                // Set system properties from .env file
                // Spring Boot reads from system properties when resolving ${MONGO_URI}
                dotenv.entries().forEach(entry -> {
                    String key = entry.getKey();
                    String value = entry.getValue();
                    // Only set if not already set as environment variable (env vars take precedence)
                    if (System.getenv(key) == null) {
                        System.setProperty(key, value);
                    }
                });
                
                System.out.println("✓ Loaded environment variables from .env file");
            } catch (Exception e) {
                System.err.println("⚠ Warning: Could not load .env file: " + e.getMessage());
                System.err.println("  Make sure to set MONGO_URI as a system environment variable instead.");
            }
        }
    }
}

