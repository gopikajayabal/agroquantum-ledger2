package com.agroquantumledger.blockchain;

import com.agroquantumledger.entity.BlockchainBlock;
import com.agroquantumledger.entity.MlkemKey;
import com.agroquantumledger.entity.MldsaKey;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.exception.BlockchainValidationException;
import com.agroquantumledger.pqc.AesGcmUtil;
import com.agroquantumledger.pqc.MlDsaService;
import com.agroquantumledger.pqc.MlKemService;
import com.agroquantumledger.pqc.PqcKeyPair;
import com.agroquantumledger.repository.BlockchainBlockRepository;
import com.agroquantumledger.repository.MlkemKeyRepository;
import com.agroquantumledger.repository.MldsaKeyRepository;
import com.agroquantumledger.util.HashUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

/**
 * Permissioned ledger engine.
 *
 * submit → ML-KEM wrap AES key → AES-GCM encrypt JSON → SHA-256 canonical
 * ciphertext → ML-DSA sign → link previous hash → persist.
 */
@Service
public class BlockchainService {

    private static final Logger log = LoggerFactory.getLogger(BlockchainService.class);
    private static final String GENESIS_HASH = "0".repeat(64);

    private final BlockchainBlockRepository blockRepository;
    private final MldsaKeyRepository mldsaKeyRepository;
    private final MlkemKeyRepository mlkemKeyRepository;
    private final MlDsaService mlDsaService;
    private final MlKemService mlKemService;

    public BlockchainService(BlockchainBlockRepository blockRepository, MldsaKeyRepository mldsaKeyRepository,
                              MlkemKeyRepository mlkemKeyRepository, MlDsaService mlDsaService,
                              MlKemService mlKemService) {
        this.blockRepository = blockRepository;
        this.mldsaKeyRepository = mldsaKeyRepository;
        this.mlkemKeyRepository = mlkemKeyRepository;
        this.mlDsaService = mlDsaService;
        this.mlKemService = mlKemService;
    }

    @Transactional
    public BlockchainBlock submitTransaction(TransactionRequest request) {
        validate(request);

        User initiator = request.initiator();
        MldsaKey signingKey = getOrCreateSigningKey(initiator);
        MlkemKey wrappingKey = getOrCreateWrappingKey(initiator);

        String previousHash = blockRepository.findTopByOrderByBlockIdDesc()
                .map(BlockchainBlock::getCurrentHash)
                .orElse(GENESIS_HASH);

        long nonce = new SecureRandom().nextLong(Long.MAX_VALUE);
        LocalDateTime timestamp = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        MlKemService.KeyEncapsulation kem = mlKemService.encapsulate(wrappingKey.getPublicKeyBase64());
        AesGcmUtil.SealedPayload sealed = AesGcmUtil.encrypt(kem.sharedSecret(), request.transactionDataJson());

        String canonicalPayload = buildCanonicalPayload(
                previousHash,
                timestamp,
                request.productCode(),
                request.batchNumber(),
                initiator.getEmail(),
                String.valueOf(initiator.getRole()),
                request.transactionType(),
                sealed.ciphertextBase64(),
                nonce,
                true,
                kem.encapsulationBase64(),
                sealed.ivBase64());
        String sha256Hash = HashUtil.sha256(canonicalPayload);

        String signature = mlDsaService.sign(signingKey.getPrivateKeyBase64(), sha256Hash);
        boolean verified = mlDsaService.verify(signingKey.getPublicKeyBase64(), sha256Hash, signature);
        if (!verified) {
            throw new BlockchainValidationException("ML-DSA signature verification failed for new block");
        }

        BlockchainBlock block = BlockchainBlock.builder()
                .timestamp(timestamp)
                .previousHash(previousHash)
                .currentHash(sha256Hash)
                .productCode(request.productCode())
                .batchNumber(request.batchNumber())
                .user(initiator)
                .userRole(initiator.getRole())
                .transactionType(request.transactionType())
                .transactionData(sealed.ciphertextBase64())
                .kemEncapsulation(kem.encapsulationBase64())
                .kemIv(sealed.ivBase64())
                .payloadEncrypted(true)
                .sha256Hash(sha256Hash)
                .digitalSignature(signature)
                .publicKey(signingKey.getPublicKeyBase64())
                .nonce(nonce)
                .status("VALID")
                .build();

        BlockchainBlock saved = blockRepository.save(block);
        saved.setDecryptedTransactionData(request.transactionDataJson());
        log.info("Block #{} appended (ML-KEM + AES-GCM, ML-DSA) product={} type={} by={}",
                saved.getBlockId(), saved.getProductCode(), saved.getTransactionType(), initiator.getEmail());
        return saved;
    }

    private MldsaKey getOrCreateSigningKey(User user) {
        return mldsaKeyRepository.findByUser(user).orElseGet(() -> {
            PqcKeyPair keyPair = mlDsaService.generateKeyPair();
            MldsaKey key = mldsaKeyRepository.save(Objects.requireNonNull(MldsaKey.builder()
                    .user(user)
                    .publicKeyBase64(keyPair.publicKeyBase64())
                    .privateKeyBase64(keyPair.privateKeyBase64())
                    .algorithm("ML-DSA-65")
                    .build()));
            log.warn("Generated a missing ML-DSA key pair for existing user id={}", user.getId());
            return key;
        });
    }

    private MlkemKey getOrCreateWrappingKey(User user) {
        return mlkemKeyRepository.findByUser(user).orElseGet(() -> {
            PqcKeyPair keyPair = mlKemService.generateKeyPair();
            MlkemKey key = mlkemKeyRepository.save(Objects.requireNonNull(MlkemKey.builder()
                    .user(user)
                    .publicKeyBase64(keyPair.publicKeyBase64())
                    .privateKeyBase64(keyPair.privateKeyBase64())
                    .algorithm("ML-KEM-768")
                    .build()));
            log.warn("Generated a missing ML-KEM key pair for existing user id={}", user.getId());
            return key;
        });
    }

    private void validate(TransactionRequest request) {
        if (request.initiator() == null) {
            throw new BlockchainValidationException("Transaction initiator is required");
        }
        if (request.transactionType() == null || request.transactionType().isBlank()) {
            throw new BlockchainValidationException("Transaction type is required");
        }
        if (request.transactionDataJson() == null || request.transactionDataJson().isBlank()) {
            throw new BlockchainValidationException("Transaction payload is required");
        }
    }

    private String buildCanonicalPayload(String previousHash, LocalDateTime timestamp, String productCode,
                                          String batchNumber, String email, String role, String transactionType,
                                          String storedPayload, long nonce, boolean encrypted,
                                          String kemEncapsulation, String kemIv) {
        StringBuilder sb = new StringBuilder();
        sb.append(previousHash).append('|')
                .append(timestamp).append('|')
                .append(nullToEmpty(productCode)).append('|')
                .append(nullToEmpty(batchNumber)).append('|')
                .append(nullToEmpty(email)).append('|')
                .append(nullToEmpty(role)).append('|')
                .append(nullToEmpty(transactionType)).append('|')
                .append(nullToEmpty(storedPayload)).append('|')
                .append(nonce);
        if (encrypted) {
            sb.append('|').append(nullToEmpty(kemEncapsulation)).append('|').append(nullToEmpty(kemIv));
        }
        return sb.toString();
    }

    private String rebuildCanonical(BlockchainBlock block) {
        String email = block.getUser() != null ? block.getUser().getEmail() : "";
        String role = block.getUserRole() != null ? block.getUserRole().name() : "";
        return buildCanonicalPayload(
                block.getPreviousHash(),
                block.getTimestamp(),
                block.getProductCode(),
                block.getBatchNumber(),
                email,
                role,
                block.getTransactionType(),
                block.getTransactionData(),
                block.getNonce(),
                block.isPayloadEncrypted(),
                block.getKemEncapsulation(),
                block.getKemIv());
    }

    public List<BlockchainBlock> getHistoryForProduct(String productCode) {
        List<BlockchainBlock> history = blockRepository.findByProductCodeOrderByBlockIdAsc(productCode);
        history.forEach(this::revealPayload);
        return history;
    }

    public List<BlockchainBlock> getFullChain() {
        List<BlockchainBlock> chain = blockRepository.findAllByOrderByBlockIdAsc();
        chain.forEach(this::revealPayload);
        return chain;
    }

    /**
     * Checks previous-hash links, recomputes SHA-256 over the stored canonical
     * fields (including ciphertext + KEM blob), then verifies the ML-DSA signature.
     */
    public ChainValidationResult validateChain() {
        List<BlockchainBlock> chain = blockRepository.findAllByOrderByBlockIdAsc();
        String expectedPrevious = GENESIS_HASH;

        for (BlockchainBlock block : chain) {
            if (!block.getPreviousHash().equals(expectedPrevious)) {
                return new ChainValidationResult(false,
                        "Chain broken at block #" + block.getBlockId() + ": previousHash mismatch");
            }

            String recomputed = HashUtil.sha256(rebuildCanonical(block));
            if (!recomputed.equals(block.getCurrentHash()) || !recomputed.equals(block.getSha256Hash())) {
                return new ChainValidationResult(false,
                        "Hash mismatch at block #" + block.getBlockId()
                                + ": stored block fields do not match currentHash");
            }

            boolean sigOk = mlDsaService.verify(block.getPublicKey(), block.getSha256Hash(), block.getDigitalSignature());
            if (!sigOk) {
                return new ChainValidationResult(false,
                        "Invalid ML-DSA signature at block #" + block.getBlockId());
            }
            expectedPrevious = block.getCurrentHash();
        }
        return new ChainValidationResult(true, "Chain is valid (" + chain.size() + " blocks)");
    }

    private void revealPayload(BlockchainBlock block) {
        if (!block.isPayloadEncrypted()) {
            block.setDecryptedTransactionData(block.getTransactionData());
            return;
        }
        if (block.getKemEncapsulation() == null || block.getKemIv() == null || block.getUser() == null) {
            return;
        }
        mlkemKeyRepository.findByUser(block.getUser()).ifPresent(kemKey -> {
            try {
                byte[] shared = mlKemService.decapsulate(kemKey.getPrivateKeyBase64(), block.getKemEncapsulation());
                String plaintext = AesGcmUtil.decrypt(shared, block.getKemIv(), block.getTransactionData());
                block.setDecryptedTransactionData(plaintext);
            } catch (Exception e) {
                log.warn("Could not decrypt payload for block #{}: {}", block.getBlockId(), e.getMessage());
            }
        });
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    public record ChainValidationResult(boolean valid, String message) {
    }
}
