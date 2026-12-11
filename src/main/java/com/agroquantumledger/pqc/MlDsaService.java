package com.agroquantumledger.pqc;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.pqc.jcajce.provider.BouncyCastlePQCProvider;
import org.bouncycastle.pqc.jcajce.spec.DilithiumParameterSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * ML-DSA service — NIST FIPS 204 post-quantum digital signature scheme, implemented via
 * Bouncy Castle's Dilithium API (Dilithium is the algorithm ML-DSA was standardized from; BC's
 * Dilithium implementation is what this project uses under the hood for signing and verification).
 * Every blockchain transaction created anywhere in the supply chain is signed with the
 * initiating user's private key before the block is appended to the chain, and verified with
 * their public key on read.
 */
@Service
public class MlDsaService {

    private static final Logger log = LoggerFactory.getLogger(MlDsaService.class);
    private static final String ALGORITHM = "Dilithium";

    static {
        if (Security.getProvider(BouncyCastlePQCProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastlePQCProvider());
        }
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    /** Generates a fresh Dilithium3 (ML-DSA-65 equivalent) signing key pair for a newly registered user. */
    public PqcKeyPair generateKeyPair() {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance(ALGORITHM, BouncyCastlePQCProvider.PROVIDER_NAME);
            kpg.initialize(DilithiumParameterSpec.dilithium3);
            KeyPair keyPair = kpg.generateKeyPair();

            String pub = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
            String priv = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
            return new PqcKeyPair(pub, priv);
        } catch (Exception e) {
            log.error("ML-DSA (Dilithium) key generation failed", e);
            throw new IllegalStateException("Failed to generate ML-DSA key pair", e);
        }
    }

    /** Signs arbitrary data (typically the SHA-256 hash / canonical JSON of a transaction) with a Base64 private key. */
    public String sign(String base64PrivateKey, String data) {
        try {
            KeyFactory kf = KeyFactory.getInstance(ALGORITHM, BouncyCastlePQCProvider.PROVIDER_NAME);
            PrivateKey privateKey = kf.generatePrivate(
                    new PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64PrivateKey)));

            Signature signature = Signature.getInstance(ALGORITHM, BouncyCastlePQCProvider.PROVIDER_NAME);
            signature.initSign(privateKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            byte[] signed = signature.sign();
            return Base64.getEncoder().encodeToString(signed);
        } catch (Exception e) {
            log.error("ML-DSA (Dilithium) signing failed", e);
            throw new IllegalStateException("Failed to sign transaction with ML-DSA", e);
        }
    }

    /** Verifies a Base64-encoded signature over {@code data} using the signer's Base64 public key. */
    public boolean verify(String base64PublicKey, String data, String base64Signature) {
        try {
            KeyFactory kf = KeyFactory.getInstance(ALGORITHM, BouncyCastlePQCProvider.PROVIDER_NAME);
            PublicKey publicKey = kf.generatePublic(
                    new X509EncodedKeySpec(Base64.getDecoder().decode(base64PublicKey)));

            Signature signature = Signature.getInstance(ALGORITHM, BouncyCastlePQCProvider.PROVIDER_NAME);
            signature.initVerify(publicKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            return signature.verify(Base64.getDecoder().decode(base64Signature));
        } catch (Exception e) {
            log.warn("ML-DSA (Dilithium) signature verification failed/could not be evaluated: {}", e.getMessage());
            return false;
        }
    }
}
