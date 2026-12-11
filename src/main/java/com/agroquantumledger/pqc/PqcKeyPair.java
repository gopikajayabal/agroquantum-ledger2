package com.agroquantumledger.pqc;

/** Simple carrier for a Base64-encoded post-quantum key pair. */
public record PqcKeyPair(String publicKeyBase64, String privateKeyBase64) {
}
