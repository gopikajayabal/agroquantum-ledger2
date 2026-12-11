package com.agroquantumledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

import java.security.Security;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

/**
 * AgroQuantum Ledger
 * A Secure and Intelligent Agriculture Supply Chain Using Blockchain and Post-Quantum Cryptography.
 *
 * Registers the Bouncy Castle security provider at startup so that ML-KEM (Kyber)
 * and ML-DSA (Dilithium) algorithms are available to {@link com.agroquantumledger.pqc}.
 */
@SpringBootApplication
@EnableAsync
public class AgroQuantumLedgerApplication {

    public static void main(String[] args) {
        Security.addProvider(new BouncyCastleProvider());
        SpringApplication.run(AgroQuantumLedgerApplication.class, args);
    }
}
