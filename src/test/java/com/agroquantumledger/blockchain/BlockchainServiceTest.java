package com.agroquantumledger.blockchain;

import com.agroquantumledger.entity.BlockchainBlock;
import com.agroquantumledger.entity.MlkemKey;
import com.agroquantumledger.entity.MldsaKey;
import com.agroquantumledger.entity.Role;
import com.agroquantumledger.entity.User;
import com.agroquantumledger.pqc.AesGcmUtil;
import com.agroquantumledger.pqc.MlDsaService;
import com.agroquantumledger.pqc.MlKemService;
import com.agroquantumledger.repository.BlockchainBlockRepository;
import com.agroquantumledger.repository.MlkemKeyRepository;
import com.agroquantumledger.repository.MldsaKeyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BlockchainServiceTest {

    @Mock
    private BlockchainBlockRepository blockRepository;
    @Mock
    private MldsaKeyRepository mldsaKeyRepository;
    @Mock
    private MlkemKeyRepository mlkemKeyRepository;

    private final MlDsaService mlDsaService = new MlDsaService();
    private final MlKemService mlKemService = new MlKemService();

    private BlockchainService blockchainService;
    private User farmer;

    @BeforeEach
    void setUp() {
        blockchainService = new BlockchainService(blockRepository, mldsaKeyRepository, mlkemKeyRepository,
                mlDsaService, mlKemService);
        farmer = User.builder()
                .id(12L)
                .email("farmer@example.test")
                .fullName("Test Farmer")
                .mobileNumber("0000000000")
                .password("test")
                .role(Role.FARMER)
                .build();

        when(mldsaKeyRepository.findByUser(farmer)).thenReturn(Optional.empty());
        when(mlkemKeyRepository.findByUser(farmer)).thenReturn(Optional.empty());
        when(mldsaKeyRepository.save(any(MldsaKey.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(mlkemKeyRepository.save(any(MlkemKey.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(blockRepository.findTopByOrderByBlockIdDesc()).thenReturn(Optional.empty());
        when(blockRepository.save(any(BlockchainBlock.class))).thenAnswer(invocation -> {
            BlockchainBlock block = invocation.getArgument(0);
            block.setBlockId(1L);
            return block;
        });
    }

    @Test
    void submissionCreatesMissingKeysAndAppendsVerifiableHarvestBlock() {
        String payload = "{\"cropName\":\"Mango\",\"quantityKg\":42.0}";

        BlockchainBlock block = blockchainService.submitTransaction(new TransactionRequest(
                farmer, "PRD-BATCH-1", "BATCH-1", "HARVEST_REGISTERED", payload));

        assertThat(block.getBlockId()).isEqualTo(1L);
        assertThat(block.getTransactionType()).isEqualTo("HARVEST_REGISTERED");
        assertThat(mlDsaService.verify(block.getPublicKey(), block.getSha256Hash(), block.getDigitalSignature()))
                .isTrue();

        MldsaKey signingKey = verifySavedSigningKey();
        MlkemKey wrappingKey = verifySavedWrappingKey();
        byte[] sharedSecret = mlKemService.decapsulate(
                wrappingKey.getPrivateKeyBase64(), block.getKemEncapsulation());
        assertThat(AesGcmUtil.decrypt(sharedSecret, block.getKemIv(), block.getTransactionData()))
                .isEqualTo(payload);

        assertThat(signingKey.getAlgorithm()).isEqualTo("ML-DSA-65");
        assertThat(wrappingKey.getAlgorithm()).isEqualTo("ML-KEM-768");
        verify(blockRepository).save(block);
    }

    private MldsaKey verifySavedSigningKey() {
        var captor = org.mockito.ArgumentCaptor.forClass(MldsaKey.class);
        verify(mldsaKeyRepository).save(captor.capture());
        return captor.getValue();
    }

    private MlkemKey verifySavedWrappingKey() {
        var captor = org.mockito.ArgumentCaptor.forClass(MlkemKey.class);
        verify(mlkemKeyRepository).save(captor.capture());
        return captor.getValue();
    }
}
