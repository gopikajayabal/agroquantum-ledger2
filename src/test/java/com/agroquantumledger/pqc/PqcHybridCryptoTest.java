package com.agroquantumledger.pqc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PqcHybridCryptoTest {

    @Test
    void mlKemRoundTripThenAesGcmProtectsJson() {
        MlKemService kem = new MlKemService();
        PqcKeyPair keys = kem.generateKeyPair();

        String plaintext = "{\"cropName\":\"Wheat\",\"quantityKg\":120}";
        MlKemService.KeyEncapsulation capsule = kem.encapsulate(keys.publicKeyBase64());
        assertFalse(capsule.encapsulationBase64().isBlank());

        AesGcmUtil.SealedPayload sealed = AesGcmUtil.encrypt(capsule.sharedSecret(), plaintext);
        assertNotEquals(plaintext, sealed.ciphertextBase64());

        byte[] recovered = kem.decapsulate(keys.privateKeyBase64(), capsule.encapsulationBase64());
        String decrypted = AesGcmUtil.decrypt(recovered, sealed.ivBase64(), sealed.ciphertextBase64());
        assertEquals(plaintext, decrypted);
    }

    @Test
    void mlDsaSignsHashedCiphertext() {
        MlKemService kem = new MlKemService();
        MlDsaService dsa = new MlDsaService();
        PqcKeyPair kemKeys = kem.generateKeyPair();
        PqcKeyPair dsaKeys = dsa.generateKeyPair();

        MlKemService.KeyEncapsulation capsule = kem.encapsulate(kemKeys.publicKeyBase64());
        AesGcmUtil.SealedPayload sealed = AesGcmUtil.encrypt(capsule.sharedSecret(), "{\"event\":\"HARVEST_REGISTERED\"}");
        String hash = com.agroquantumledger.util.HashUtil.sha256(sealed.ciphertextBase64() + capsule.encapsulationBase64());

        String signature = dsa.sign(dsaKeys.privateKeyBase64(), hash);
        assertTrue(dsa.verify(dsaKeys.publicKeyBase64(), hash, signature));
        assertFalse(dsa.verify(dsaKeys.publicKeyBase64(), "tampered", signature));
    }
}
