package com.agroquantumledger.pqc;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Symmetric layer used with ML-KEM: the KEM shared secret is hashed to a 256-bit
 * AES key, then the supply-chain JSON is sealed with AES-GCM.
 */
public final class AesGcmUtil {

    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_BITS = 128;

    private AesGcmUtil() {
    }

    public record SealedPayload(String ivBase64, String ciphertextBase64) {
    }

    public static SealedPayload encrypt(byte[] kemSharedSecret, String plaintext) {
        try {
            byte[] key = aesKeyFromSharedSecret(kemSharedSecret);
            byte[] iv = new byte[GCM_IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            return new SealedPayload(
                    Base64.getEncoder().encodeToString(iv),
                    Base64.getEncoder().encodeToString(ciphertext));
        } catch (Exception e) {
            throw new IllegalStateException("AES-GCM encryption failed", e);
        }
    }

    public static String decrypt(byte[] kemSharedSecret, String ivBase64, String ciphertextBase64) {
        try {
            byte[] key = aesKeyFromSharedSecret(kemSharedSecret);
            byte[] iv = Base64.getDecoder().decode(ivBase64);
            byte[] ciphertext = Base64.getDecoder().decode(ciphertextBase64);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("AES-GCM decryption failed", e);
        }
    }

    static byte[] aesKeyFromSharedSecret(byte[] kemSharedSecret) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(kemSharedSecret);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
