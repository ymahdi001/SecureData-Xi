package fr.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import fr.pd2s.backend.decryption.AsymmetricDecryptService;
import fr.pd2s.backend.decryption.SymmetricDecryptService;
import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DecryptionServiceTest {

  @Mock private SymmetricDecryptService aesService;
  @Mock private AsymmetricDecryptService rsaService;

  @InjectMocks private DecryptionService decryptionService;

  @Test
  void shouldDecryptRecordList() throws Exception {
    EncryptedDataRecord record =
        EncryptedDataRecord.builder()
            .tag("tag1")
            .encryptedKs("encryptedKey")
            .encryptedPayload("payload")
            .iv("ivBase64")
            .build();

    byte[] mockedAesKey = new byte[16];
    when(rsaService.decryptKey("encryptedKey")).thenReturn(mockedAesKey);
    when(aesService.decrypt(eq("payload"), eq(mockedAesKey), any()))
        .thenReturn("{\"hello\":\"world\"}");

    List<DecryptedDataResponse> results = decryptionService.decrypt(List.of(record));

    assertEquals(1, results.size());
    assertEquals("tag1", results.get(0).tag());
    assertEquals("{\"hello\":\"world\"}", results.get(0).payloadJson());
  }
}
