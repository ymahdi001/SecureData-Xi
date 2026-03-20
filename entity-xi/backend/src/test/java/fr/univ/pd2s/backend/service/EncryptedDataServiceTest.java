package fr.univ.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fr.univ.pd2s.backend.common.IndexHashService;
import fr.univ.pd2s.backend.crypto.SymmetricCryptoService;
import fr.univ.pd2s.backend.crypto.SymmetricKey;
import fr.univ.pd2s.backend.exception.CryptoException;
import fr.univ.pd2s.backend.mapper.EncryptionMapper;
import fr.univ.pd2s.backend.model.DepositStatistics;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptedDataResponse;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.model.EncryptionResult;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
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
    DepositStatistics stats = service.encryptAndStoreBatch(request);

    // ---------- THEN ----------
    ArgumentCaptor<EncryptedData> captor = ArgumentCaptor.forClass(EncryptedData.class);

    verify(repository).save(captor.capture());

    assertNotNull(captor.getValue());
    assertNotNull(stats);
    assertEquals(1, stats.validCount());
    assertEquals(0, stats.invalidCount());
    assertNotNull(stats.durationMs());

    verify(symmetricCrypto).generateKey();
    verify(symmetricCrypto).encrypt(eq(expectedJson), eq(aesKey));
    verify(indexHashService).generateCompositeIndexes(attributes);
  }

  @Test
  void encryptAndStoreBatch_shouldNotStoreDataWithoutIndex() throws Exception {
    // ---------- GIVEN ----------
    Map<String, String> attributes =
        Map.of(
            "firstname", "Alice",
            "email", "alice@example.com",
            "age", "30");

    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), "TAG1");

    // index hash
    Map<String, String> indexHash = Map.of();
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

    verify(indexHashService).generateCompositeIndexes(attributes);
    verify(symmetricCrypto, never()).generateKey();
    verify(symmetricCrypto, never()).encrypt(eq(expectedJson), eq(aesKey));
    verify(repository, never()).save(captor.capture());
  }

  /* Tests that, given three entries following the pattern {VALID, INVALID, VALID},
   * the invalid one is correctly skipped while the other two are saved.
   */
  @Test
  void encryptAndStoreBatch_shouldSkipDataWithoutIndexAndStoreDataWithIndex() throws Exception {
    // ---------- GIVEN ----------
    Map<String, String> attributes1 =
        Map.of(
            "firstname", "Bob",
            "lastname", "Marley",
            "email", "bob@example.com",
            "age", "30");
    Map<String, String> attributes2 =
        Map.of(
            "firstname", "Alice",
            "email", "alice@example.com",
            "age", "30");
    Map<String, String> attributes3 =
        Map.of(
            "firstname", "Charlie",
            "lastname", "Chaplin",
            "email", "charlie@example.com",
            "city", "Cityville",
            "age", "30");

    EncryptionBatchRequest request =
        new EncryptionBatchRequest(List.of(attributes1, attributes2, attributes3), "TAG1");

    // index hash
    Map<String, String> indexHash1 = Map.of("firstname_lastname", "hash1");
    Map<String, String> indexHash2 = Map.of();
    Map<String, String> indexHash3 =
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2");
    ;
    when(indexHashService.generateCompositeIndexes(attributes1)).thenReturn(indexHash1);
    when(indexHashService.generateCompositeIndexes(attributes2)).thenReturn(indexHash2);
    when(indexHashService.generateCompositeIndexes(attributes3)).thenReturn(indexHash3);

    // JSON mapping
    String expectedJson1 = "{\"firstname\":\"Bob\"}";
    String expectedJson2 = "{\"firstname\":\"Alice\"}";
    String expectedJson3 = "{\"firstname\":\"Charlie\"}";
    when(mapper.toJson(attributes1)).thenReturn(expectedJson1);
    when(mapper.toJson(attributes2)).thenReturn(expectedJson2);
    when(mapper.toJson(attributes3)).thenReturn(expectedJson3);

    // AES key
    SymmetricKey aesKey = mock(SymmetricKey.class);
    when(symmetricCrypto.generateKey()).thenReturn(aesKey);

    // AES encryption
    EncryptionResult aesResult1 = new EncryptionResult("cipherText1", "ignored", "iv");
    EncryptionResult aesResult2 = new EncryptionResult("cipherText2", "ignored", "iv");
    EncryptionResult aesResult3 = new EncryptionResult("cipherText3", "ignored", "iv");
    when(symmetricCrypto.encrypt(eq(expectedJson1), eq(aesKey))).thenReturn(aesResult1);
    when(symmetricCrypto.encrypt(eq(expectedJson2), eq(aesKey))).thenReturn(aesResult2);
    when(symmetricCrypto.encrypt(eq(expectedJson3), eq(aesKey))).thenReturn(aesResult3);

    // entity mapping
    EncryptedData encryptedData1 = new EncryptedData();
    EncryptedData encryptedData2 = new EncryptedData();
    EncryptedData encryptedData3 = new EncryptedData();
    when(mapper.toEncryptedData(any(), eq("TAG1"), eq(indexHash1))).thenReturn(encryptedData1);
    when(mapper.toEncryptedData(any(), eq("TAG1"), eq(indexHash2))).thenReturn(encryptedData2);
    when(mapper.toEncryptedData(any(), eq("TAG1"), eq(indexHash3))).thenReturn(encryptedData3);

    // ---------- WHEN ----------
    service.encryptAndStoreBatch(request);

    // ---------- THEN ----------
    verify(indexHashService).generateCompositeIndexes(attributes1);
    verify(indexHashService).generateCompositeIndexes(attributes2);
    verify(indexHashService).generateCompositeIndexes(attributes3);
    verify(symmetricCrypto, times(2)).generateKey();
    verify(symmetricCrypto).encrypt(eq(expectedJson1), eq(aesKey));
    verify(symmetricCrypto).encrypt(eq(expectedJson3), eq(aesKey));
    verify(repository).save(encryptedData1);
    verify(repository).save(encryptedData3);
  }

  @Test
  void testEncryptAndStoreBatch_shouldOnlyStoreOneCopyOfDuplicata() throws Exception {
    Map<String, String> attributes1 =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com");

    Map<String, String> attributes2 =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com");

    EncryptionBatchRequest request =
        new EncryptionBatchRequest(List.of(attributes1, attributes2), "TAG1");

    // index hash
    Map<String, String> indexHash1 =
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2");
    Map<String, String> indexHash2 =
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2");

    when(indexHashService.generateCompositeIndexes(attributes1)).thenReturn(indexHash1);
    when(indexHashService.generateCompositeIndexes(attributes2)).thenReturn(indexHash2);

    // JSON mapping
    String expectedJson1 = "{\"firstname\":\"Alice\"}";
    String expectedJson2 = "{\"firstname\":\"Alice\"}";
    when(mapper.toJson(attributes1)).thenReturn(expectedJson1);
    when(mapper.toJson(attributes2)).thenReturn(expectedJson2);

    // AES key
    SymmetricKey aesKey = mock(SymmetricKey.class);
    when(symmetricCrypto.generateKey()).thenReturn(aesKey);

    // AES encryption
    EncryptionResult aesResult1 = new EncryptionResult("cipherText1", "ignored", "iv");
    EncryptionResult aesResult2 = new EncryptionResult("cipherText1", "ignored", "iv");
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

    verify(repository).save(any());
    verify(mapper).toEncryptedData(any(EncryptionResult.class), eq("TAG1"), any());
    verify(symmetricCrypto).encrypt(any(), eq(aesKey));
    verify(indexHashService).generateCompositeIndexes(attributes1);
  }

  @Test
  void testEncryptAndStoreBatch_shouldStoreBothDuplicataWithDifferentTags() throws Exception {
    Map<String, String> attributes =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com");

    EncryptionBatchRequest request1 = new EncryptionBatchRequest(List.of(attributes), "TAG1");
    EncryptionBatchRequest request2 = new EncryptionBatchRequest(List.of(attributes), "TAG2");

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
    EncryptionResult aesResult = new EncryptionResult("cipherText1", "ignored", "iv");
    when(symmetricCrypto.encrypt(eq(expectedJson), eq(aesKey))).thenReturn(aesResult);

    // entity mapping
    EncryptedData encryptedData1 = new EncryptedData();
    EncryptedData encryptedData2 = new EncryptedData();

    when(mapper.toEncryptedData(any(), eq("TAG1"), eq(indexHash))).thenReturn(encryptedData1);
    when(mapper.toEncryptedData(any(), eq("TAG2"), eq(indexHash))).thenReturn(encryptedData2);

    // ---------- WHEN ----------
    service.encryptAndStoreBatch(request1);
    service.encryptAndStoreBatch(request2);

    // ---------- THEN ----------

    verify(indexHashService, times(2)).generateCompositeIndexes(attributes);
    verify(mapper, times(2)).toEncryptedData(any(EncryptionResult.class), any(), any());
    verify(symmetricCrypto, times(2)).encrypt(any(), eq(aesKey));
    verify(repository, times(2)).save(any());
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
    DepositStatistics stats = service.encryptAndStoreBatch(request);

    // ---------- THEN ----------

    verify(repository).save(encryptedData1);
    verify(repository).save(encryptedData2);
    verify(mapper, times(2)).toEncryptedData(any(EncryptionResult.class), eq("TAG1"), any());
    verify(symmetricCrypto, times(2)).encrypt(any(), eq(aesKey));
    verify(indexHashService).generateCompositeIndexes(attributes1);
    verify(indexHashService).generateCompositeIndexes(attributes2);

    assertNotNull(stats);
    assertEquals(2, stats.validCount());
    assertEquals(0, stats.invalidCount());
  }

  //  Test negative
  @Test
  void testEncrypt_ShouldThrowsException_WhenEncryptionFails() throws Exception {
    Map<String, String> attributes =
        Map.of(
            "firstname", "Alice",
            "lastname", "Smith",
            "email", "alice@example.com");

    Map<String, String> indexHash =
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2");

    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), "TAG1");

    when(indexHashService.generateCompositeIndexes(attributes)).thenReturn(indexHash);
    when(mapper.toJson(attributes)).thenReturn("{\"firstname\":\"Alice\"}");
    when(symmetricCrypto.generateKey()).thenReturn(mock(SymmetricKey.class));
    when(symmetricCrypto.encrypt(any(), any(SymmetricKey.class)))
        .thenThrow(new CryptoException("Encryption failed"));

    DepositStatistics stats = service.encryptAndStoreBatch(request);

    // Should have 1 invalid record (exception was caught)
    assertEquals(0, stats.validCount());
    assertEquals(1, stats.invalidCount());
    verifyNoInteractions(repository);
  }

  @Test
  void testSearchByIndex_shouldReturnOneMatch() {
    EncryptedData ed1 = EncryptedData.builder().encryptedPayload("payload1").build();
    ed1.setIndexHash(
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2"));

    EncryptedData ed2 = EncryptedData.builder().encryptedPayload("payload2").build();
    ed2.setIndexHash(
        Map.of(
            "firstname_lastname", "other",
            "email_city", "zzz"));

    Map<String, String> searchIndex = Map.of("firstname_lastname", "hash1");

    when(repository.searchByHashedIndexes(searchIndex)).thenReturn(List.of(ed1));

    List<EncryptedDataResponse> results = service.searchByIndex(searchIndex);

    assertEquals(1, results.size());
    assertEquals("payload1", results.get(0).encryptedPayload());
  }

  @Test
  void testSearchByIndex_shouldReturnMultipleMatchesSameTags() {
    EncryptedData ed1 = EncryptedData.builder().encryptedPayload("payload1").tag("tag1").build();
    ed1.setIndexHash(
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2"));

    EncryptedData ed2 = EncryptedData.builder().encryptedPayload("payload2").tag("tag1").build();
    ed2.setIndexHash(
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash3"));

    Map<String, String> searchIndex = Map.of("firstname_lastname", "hash1");

    when(repository.searchByHashedIndexes(searchIndex)).thenReturn(List.of(ed1, ed2));

    List<EncryptedDataResponse> results = service.searchByIndex(searchIndex);

    assertEquals(2, results.size());
  }

  @Test
  void testSearchByIndex_shouldReturnMultipleMatchesDifferentTags() {
    EncryptedData ed1 = EncryptedData.builder().encryptedPayload("payload1").tag("tag1").build();
    ed1.setIndexHash(
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash2"));

    EncryptedData ed2 = EncryptedData.builder().encryptedPayload("payload2").tag("tag2").build();
    ed2.setIndexHash(
        Map.of(
            "firstname_lastname", "hash1",
            "email_city", "hash3"));

    Map<String, String> searchIndex = Map.of("firstname_lastname", "hash1");

    when(repository.searchByHashedIndexes(searchIndex)).thenReturn(List.of(ed1, ed2));

    List<EncryptedDataResponse> results = service.searchByIndex(searchIndex);

    assertEquals(2, results.size());
  }

  // For instance, we want to retrieve everyone born in January (stored as 1 in original data),
  // we may retrieve every other unrelated data equal to 1 due to the hash being the same
  @Test
  void testSearchByIndex_shouldReturnMatchesOnlyOnRequestedIndexType() {
    EncryptedData ed1 = EncryptedData.builder().encryptedPayload("payload1").build();
    ed1.setIndexHash(
        Map.of(
            "month_of_birth", "hash(1)",
            "age", "hash(32)"));

    EncryptedData ed2 = EncryptedData.builder().encryptedPayload("payload2").build();
    ed2.setIndexHash(
        Map.of(
            "month_of_birth", "hash(10)",
            "age", "hash(1)"));

    Map<String, String> searchIndex = Map.of("month_of_birth", "hash(1)");

    when(repository.searchByHashedIndexes(searchIndex)).thenReturn(List.of(ed1));

    List<EncryptedDataResponse> results = service.searchByIndex(searchIndex);
    assertEquals(1, results.size());
    assertEquals("payload1", results.get(0).encryptedPayload());
  }

  @Test
  void testSearchByIndex_shouldReturnEmptyListIfNoData() {
    EncryptedData ed1 = EncryptedData.builder().encryptedPayload("payload1").build();
    ed1.setIndexHash(
        Map.of(
            "firstname_lastname", "noMatchHash1",
            "email_city", "noMatchHash2"));

    EncryptedData ed2 = EncryptedData.builder().encryptedPayload("payload2").build();
    ed2.setIndexHash(
        Map.of(
            "firstname_lastname", "noMatchHash3",
            "email_city", "noMatchHash4"));

    Map<String, String> searchIndex = Map.of("firstname_lastname", "hash");

    when(repository.searchByHashedIndexes(searchIndex)).thenReturn(List.of());

    List<EncryptedDataResponse> results = service.searchByIndex(searchIndex);
    assertEquals(0, results.size());
  }

  @Nested
  class DistinctTagService {
    @Test
    void testGetDistinctTags_ShouldReturnEmptyList_WhenRepositoryReturnsNull() {
      when(repository.findDistinctTags()).thenReturn(null);

      List<String> tags = service.getDistinctTags();

      assertNotNull(tags);
      assertTrue(tags.isEmpty());
    }

    @Test
    void testGetDistinctTags_ShouldReturnTags_WhenRepositoryReturnsList() {
      List<String> expectedTags = List.of("TAG1", "TAG2");
      when(repository.findDistinctTags()).thenReturn(expectedTags);
      List<String> tags = service.getDistinctTags();
      assertNotNull(tags);
      assertTrue(tags.containsAll(expectedTags));
    }

    @Test
    void testGetDistinctTags_ShouldHandleExceptionAndReturnEmptyList() {
      when(repository.findDistinctTags()).thenThrow(new RuntimeException("Database error"));
      List<String> tags = service.getDistinctTags();
      assertNotNull(tags);
      assertTrue(tags.isEmpty());
    }
  }
}
