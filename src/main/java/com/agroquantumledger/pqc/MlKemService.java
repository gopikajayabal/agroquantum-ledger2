package com.agroquantumledger.pqc;

import org.bouncycastle.jcajce.SecretKeyWithEncapsulation;
import org.bouncycastle.jcajce.spec.KEMExtractSpec;
import org.bouncycastle.jcajce.spec.KEMGenerateSpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.pqc.jcajce.provider.BouncyCastlePQCProvider;
import org.bouncycastle.pqc.jcajce.spec.KyberParameterSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Security;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * ML-KEM (FIPS 203) via Bouncy Castle Kyber-768. Used to wrap a shared secret
 * that then encrypts ledger payloads with AES-GCM.
 */
@Service
public class MlKemService {

    private static final Logger log = LoggerFactory.getLogger(MlKemService.class);
    private static final String ALGORITHM = "Kyber";
    private static final String PROVIDER = BouncyCastlePQCProvider.PROVIDER_NAME;

    static {
        if (Security.getProvider(PROVIDER) == null) {
            Security.addProvider(new BouncyCastlePQCProvider());
        }
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    public PqcKeyPair generateKeyPair() {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance(ALGORITHM, PROVIDER);
            kpg.initialize(KyberParameterSpec.kyber768);
            KeyPair keyPair = kpg.generateKeyPair();

            String pub = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
            String priv = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
            return new PqcKeyPair(pub, priv);
        } catch (Exception e) {
            log.error("ML-KEM (Kyber) key generation failed", e);
            throw new IllegalStateException("Failed to generate ML-KEM key pair", e);
        }
    }

    /**
     * Encapsulates a fresh shared secret to {@code publicKeyBase64}.
     * The encapsulation ciphertext is stored on the block; the shared secret never is.
     */
    public KeyEncapsulation encapsulate(String publicKeyBase64) {
        try {
            PublicKey publicKey = decodePublicKey(publicKeyBase64);
            KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM, PROVIDER);
            keyGen.init(new KEMGenerateSpec(publicKey, "AES"), new SecureRandom());
            SecretKeyWithEncapsulation secEnc = (SecretKeyWithEncapsulation) keyGen.generateKey();
            return new KeyEncapsulation(
                    Base64.getEncoder().encodeToString(secEnc.getEncapsulation()),
                    secEnc.getEncoded());
        } catch (Exception e) {
            log.error("ML-KEM encapsulation failed", e);
            throw new IllegalStateException("Failed to encapsulate shared secret with ML-KEM", e);
        }
    }

    /** Recovers the shared secret from the stored encapsulation using the recipient private key. */
    public byte[] decapsulate(String privateKeyBase64, String encapsulationBase64) {
        try {
            PrivateKey privateKey = decodePrivateKey(privateKeyBase64);
            byte[] encapsulation = Base64.getDecoder().decode(encapsulationBase64);
            KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM, PROVIDER);
            keyGen.init(new KEMExtractSpec(privateKey, encapsulation, "AES"), new SecureRandom());
            SecretKeyWithEncapsulation secEnc = (SecretKeyWithEncapsulation) keyGen.generateKey();
            return secEnc.getEncoded();
        } catch (Exception e) {
            log.error("ML-KEM decapsulation failed", e);
            throw new IllegalStateException("Failed to decapsulate shared secret with ML-KEM", e);
        }
    }

    private PublicKey decodePublicKey(String publicKeyBase64) throws Exception {
        KeyFactory kf = KeyFactory.getInstance(ALGORITHM, PROVIDER);
        return kf.generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64)));
    }

    private PrivateKey decodePrivateKey(String privateKeyBase64) throws Exception {
        KeyFactory kf = KeyFactory.getInstance(ALGORITHM, PROVIDER);
        return kf.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyBase64)));
    }

    public record KeyEncapsulation(String encapsulationBase64, byte[] sharedSecret) {
    }
}
