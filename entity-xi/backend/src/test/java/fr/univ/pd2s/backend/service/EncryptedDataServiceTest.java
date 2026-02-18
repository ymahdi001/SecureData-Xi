package fr.univ.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.univ.pd2s.backend.common.IndexHashService;
import fr.univ.pd2s.backend.crypto.SymmetricCryptoService;
import fr.univ.pd2s.backend.crypto.SymmetricKey;
import fr.univ.pd2s.backend.mapper.EncryptionMapper;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.model.EncryptionResult;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class EncryptedDataServiceTest {

  private SymmetricCryptoService symmetricCrypto;
  private IndexHashService indexHashService;
  private EncryptionMapper mapper;
  private EncryptedDataRepository repository;

  private EncryptedDataService service;

  @BeforeEach
  void setUp() {
    symmetricCrypto = mock(SymmetricCryptoService.class);
    indexHashService = mock(IndexHashService.class);
    mapper = mock(EncryptionMapper.class);
    repository = mock(EncryptedDataRepository.class);

    service = new EncryptedDataService(symmetricCrypto, indexHashService, mapper, repository);
  }

  @Test
  void encryptAndStoreBatch_shouldEncryptAndPersist() throws Exception {
    // ---------- GIVEN ----------
    Map<String, String> attributes =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com",
            "city", "Paris");

    EncryptionBatchRequest request = mock(EncryptionBatchRequest.class);
    when(request.listNonEncryptedData()).thenReturn(List.of(attributes));
    when(request.tag()).thenReturn("TAG1");

    // index hash
    Map<String, String> indexHash =
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2");
    when(indexHashService.generateCompositeIndexes(attributes)).thenReturn(indexHash);

    // JSON mapping
    when(mapper.toJson(attributes)).thenReturn("{\"name\":\"Alice\"}");

    // AES key
    SymmetricKey aesKey = mock(SymmetricKey.class);
    when(symmetricCrypto.generateKey()).thenReturn(aesKey);

    // AES encryption
    EncryptionResult aesResult = new EncryptionResult("cipherText", "ignored", "iv");
    when(symmetricCrypto.encrypt(anyString(), eq(aesKey))).thenReturn(aesResult);

    // entity mapping
    EncryptedData encryptedData = new EncryptedData();
    when(mapper.toEncryptedData(any(), eq("TAG1"), eq(indexHash))).thenReturn(encryptedData);

    // ---------- WHEN ----------
    service.encryptAndStoreBatch(request);

    // ---------- THEN ----------
    ArgumentCaptor<EncryptedData> captor = ArgumentCaptor.forClass(EncryptedData.class);

    verify(repository).save(captor.capture());

    assertNotNull(captor.getValue());

    verify(symmetricCrypto).generateKey();
    verify(symmetricCrypto).encrypt(anyString(), eq(aesKey));
    verify(indexHashService).generateCompositeIndexes(attributes);
  }

  @Test
  void testSearchByIndex() {
    EncryptedData ed1 = new EncryptedData();
    ed1.setIndexHash(
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2"));

    EncryptedData ed2 = new EncryptedData();
    ed2.setIndexHash(
        Map.of(
            "firstname_lastname", "other",
            "email_city", "zzz"));

    when(repository.findAll()).thenReturn(List.of(ed1, ed2));

    Map<String, String> searchIndex = Map.of("firstname_lastname", "hash1");

    List<EncryptedData> results = service.searchByIndex(searchIndex);

    assertEquals(1, results.size());
    assertEquals(ed1, results.get(0));
  }
}
