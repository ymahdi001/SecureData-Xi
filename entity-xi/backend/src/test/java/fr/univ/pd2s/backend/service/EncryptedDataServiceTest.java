package fr.univ.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fr.univ.pd2s.backend.common.IndexHashService;
import fr.univ.pd2s.backend.crypto.SymmetricCryptoService;
import fr.univ.pd2s.backend.crypto.SymmetricKey;
import fr.univ.pd2s.backend.exception.CryptoException;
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

    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), "TAG1");

    // index hash
    Map<String, String> indexHash =
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2");
    when(indexHashService.generateCompositeIndexes(attributes)).thenReturn(indexHash);

    // JSON mapping
    String expectedJson = "{\"firstname\":\"Alice\"}";
    when(mapper.toJson(attributes)).thenReturn(expectedJson);

    // AES key
    SymmetricKey aesKey = mock(SymmetricKey.class);
    when(symmetricCrypto.generateKey()).thenReturn(aesKey);

    // AES encryption
    EncryptionResult aesResult = new EncryptionResult("cipherText", "ignored", "iv");
    when(symmetricCrypto.encrypt(eq(expectedJson), eq(aesKey))).thenReturn(aesResult);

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
    verify(symmetricCrypto).encrypt(eq(expectedJson), eq(aesKey));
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

  @Test
  void testEncryptAndStoreBatch_ShouldSaveAllData_WhenSuccessful() throws Exception {
    Map<String, String> attributes1 =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com");

    Map<String, String> attributes2 =
        Map.of(
            "firstname", "test",
            "lastname", "tester",
            "email", "test@example.com");

    EncryptionBatchRequest request =
        new EncryptionBatchRequest(List.of(attributes1, attributes2), "TAG1");

    // index hash
    Map<String, String> indexHash1 =
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2");
    Map<String, String> indexHash2 =
        Map.of(
            "firstname_lastname", "hash3",
            "email_city", "hash4");

    when(indexHashService.generateCompositeIndexes(attributes1)).thenReturn(indexHash1);
    when(indexHashService.generateCompositeIndexes(attributes2)).thenReturn(indexHash2);

    // JSON mapping
    String expectedJson1 = "{\"firstname\":\"Alice\"}";
    String expectedJson2 = "{\"firstname\":\"test\"}";
    when(mapper.toJson(attributes1)).thenReturn(expectedJson1);
    when(mapper.toJson(attributes2)).thenReturn(expectedJson2);

    // AES key
    SymmetricKey aesKey = mock(SymmetricKey.class);
    when(symmetricCrypto.generateKey()).thenReturn(aesKey);

    // AES encryption
    EncryptionResult aesResult1 = new EncryptionResult("cipherText1", "ignored", "iv");
    EncryptionResult aesResult2 = new EncryptionResult("cipherText2", "ignored", "iv");
    when(symmetricCrypto.encrypt(eq(expectedJson1), eq(aesKey))).thenReturn(aesResult1);
    when(symmetricCrypto.encrypt(eq(expectedJson2), eq(aesKey))).thenReturn(aesResult2);

    // entity mapping
    EncryptedData encryptedData1 = new EncryptedData();
    EncryptedData encryptedData2 = new EncryptedData();

    when(mapper.toEncryptedData(any(), eq("TAG1"), eq(indexHash1))).thenReturn(encryptedData1);
    when(mapper.toEncryptedData(any(), eq("TAG1"), eq(indexHash2))).thenReturn(encryptedData2);

    // ---------- WHEN ----------
    service.encryptAndStoreBatch(request);

    // ---------- THEN ----------

    verify(repository).save(encryptedData1);
    verify(repository).save(encryptedData2);
    verify(mapper, times(2)).toEncryptedData(any(EncryptionResult.class), eq("TAG1"), any());
    verify(symmetricCrypto, times(2)).encrypt(any(), eq(aesKey));
    verify(indexHashService).generateCompositeIndexes(attributes1);
    verify(indexHashService).generateCompositeIndexes(attributes2);
  }

  //  Test negative
  @Test
  void testEncrypt_ShouldThrowsException_WhenEncryptionFails() throws Exception {
    Map<String, String> attributes =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com");

    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), "TAG1");

    when(mapper.toJson(attributes)).thenReturn("{\"firstname\":\"Alice\"}");
    when(symmetricCrypto.generateKey()).thenReturn(mock(SymmetricKey.class));
    when(symmetricCrypto.encrypt(any(), any(SymmetricKey.class)))
        .thenThrow(new CryptoException("Encryption failed"));
    assertThrows(RuntimeException.class, () -> service.encryptAndStoreBatch(request));
    verifyNoInteractions(repository);
  }

  @Test
  void testEncrypt_ShouldThrowsException_WhenKeyGenerationFails() throws Exception {
    Map<String, String> attributes =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com");

    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), "TAG1");

    // Simulate a key generation failure
    when(symmetricCrypto.generateKey()).thenThrow(new CryptoException("Key generation failed"));

    RuntimeException ex =
        assertThrows(RuntimeException.class, () -> service.encryptAndStoreBatch(request));

    assertEquals("Failed to encrypt payload", ex.getMessage());
    verifyNoInteractions(repository); // Nothing is recorded
  }

  @Test
  void testEncrypt_ShouldThrowsException_WhenMappingFails() throws Exception {
    Map<String, String> attributes =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com");

    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), "TAG1");

    when(mapper.toJson(attributes)).thenReturn("{\"firstname\":\"Alice\"}");
    SymmetricKey aesKey = mock(SymmetricKey.class);
    when(symmetricCrypto.generateKey()).thenReturn(aesKey);
    when(symmetricCrypto.encrypt(any(), eq(aesKey)))
        .thenReturn(new EncryptionResult("cipher", "ks", "iv"));

    // Simulate an exception during mapping
    when(mapper.toEncryptedData(any(), eq("TAG1"), any()))
        .thenThrow(new RuntimeException("Mapping failed"));

    RuntimeException ex =
        assertThrows(RuntimeException.class, () -> service.encryptAndStoreBatch(request));

    assertEquals("Failed to encrypt payload", ex.getMessage());
    verifyNoInteractions(repository);
  }

  @Test
  void encryptAndStoreBatch_ShouldHandleDuplicateDataProperly() throws Exception {
    Map<String, String> attributes =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com");

    EncryptionBatchRequest request =
        new EncryptionBatchRequest(List.of(attributes, attributes), "TAG1");

    SymmetricKey aesKey = mock(SymmetricKey.class);
    when(symmetricCrypto.generateKey()).thenReturn(aesKey);
    when(symmetricCrypto.encrypt(any(), eq(aesKey)))
        .thenReturn(new EncryptionResult("cipher1", "ks1", "iv1"))
        .thenReturn(new EncryptionResult("cipher2", "ks2", "iv2")); // deuxième payload unique

    Map<String, String> indexHash = Map.of("firstname_lastname", "hash1");
    when(indexHashService.generateCompositeIndexes(attributes)).thenReturn(indexHash);
    when(mapper.toJson(attributes)).thenReturn("{\"firstname\":\"Alice\"}");
    when(mapper.toEncryptedData(any(), eq("TAG1"), eq(indexHash)))
        .thenReturn(new EncryptedData())
        .thenReturn(new EncryptedData());

    service.encryptAndStoreBatch(request);

    // Vérifier que save() est appelé deux fois
    verify(repository, times(2)).save(any(EncryptedData.class));
  }

  @Test
  void encryptAndStoreBatch_ShouldSaveEvenWhenNoIndexGenerated() throws Exception {
    Map<String, String> attributes = Map.of("firstname", "Alice", "lastname", "Smith");
    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), "TAG1");

    SymmetricKey aesKey = mock(SymmetricKey.class);
    when(symmetricCrypto.generateKey()).thenReturn(aesKey);
    when(symmetricCrypto.encrypt(any(), eq(aesKey)))
        .thenReturn(new EncryptionResult("cipher", "ks", "iv"));

    // No index generated
    when(indexHashService.generateCompositeIndexes(attributes)).thenReturn(Map.of());
    when(mapper.toJson(attributes)).thenReturn("{\"firstname\":\"Alice\"}");
    when(mapper.toEncryptedData(any(), eq("TAG1"), any())).thenReturn(new EncryptedData());

    service.encryptAndStoreBatch(request);

    // Verify that the data is still saved
    verify(repository).save(any(EncryptedData.class));
  }

  @Test
  void searchByIndex_ShouldReturnEmptyList_WhenNoMatchingIndex() {
    // ---------- GIVEN ----------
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

    // Mock repository to return these objects
    when(repository.findAll()).thenReturn(List.of(ed1, ed2));

    // Search with an index that doesn't exist in any object
    Map<String, String> searchIndex = Map.of("firstname_lastname", "nonexistent");

    // ---------- WHEN ----------
    List<EncryptedData> results = service.searchByIndex(searchIndex);

    // ---------- THEN ----------
    // Expect an empty list because no object matches
    assertEquals(0, results.size());
  }
}
