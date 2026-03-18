package fr.pd2s.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.pd2s.backend.audit.AuditLogger;
import fr.pd2s.backend.config.ApiEndpoints;
import fr.pd2s.backend.config.HashIndexConfig;
import fr.pd2s.backend.hashing.HashFunction;
import fr.pd2s.backend.hashing.IndexHashService;
import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import fr.pd2s.backend.service.BroadcastService;
import fr.pd2s.backend.service.DecryptionService;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class HubRControllerTest {

  private MockMvc mockMvc;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Mock private IndexHashService indexHashService;
  @Mock private BroadcastService broadcastService;
  @Mock private DecryptionService decryptionService;
  @Mock private AuditLogger auditLogger;
  @Mock private HashIndexConfig hashIndexConfig;
  @Mock private HashFunction hashFunction;

  @InjectMocks private HubRController hubRController;

  @BeforeEach
  void setUp() {
    this.mockMvc =
        MockMvcBuilders.standaloneSetup(hubRController)
            .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
            .build();
  }

  @Test
  void shouldProcessSearchRequestAndReturnDecryptedData() throws Exception {
    Map<String, String> clearTextQuery = Map.of("firstname", "John");
    Map<String, String> hashedQuery = Map.of("h:firstname", "hash-of-john");

    given(hashFunction.hash(anyString()))
        .willAnswer(invocation -> "h:" + invocation.getArgument(0));
    given(hashIndexConfig.getHashIndexes()).willReturn(List.of(List.of("firstname")));

    EncryptedDataRecord mockEncryptedRecord =
        EncryptedDataRecord.builder().id("1").tag("TAG1").encryptedPayload("cipher-data").build();
    List<EncryptedDataRecord> encryptedList = List.of(mockEncryptedRecord);

    DecryptedDataResponse mockDecryptedResponse =
        new DecryptedDataResponse("TAG1", "{\"name\":\"John\"}");

    given(indexHashService.generateCompositeIndexes(clearTextQuery)).willReturn(hashedQuery);
    given(broadcastService.fetchFromAllXiNodes(hashedQuery)).willReturn(encryptedList);
    given(decryptionService.decrypt(encryptedList)).willReturn(List.of(mockDecryptedResponse));

    mockMvc
        .perform(
            post(ApiEndpoints.SEARCH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clearTextQuery)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].tag").value("TAG1"));

    then(indexHashService).should().generateCompositeIndexes(clearTextQuery);
    then(broadcastService).should().fetchFromAllXiNodes(hashedQuery);
    then(decryptionService).should().decrypt(encryptedList);
  }

  @Test
  void shouldReturnEmptyListWhenNoRecordsFoundOnXiNodes() throws Exception {
    Map<String, String> clearTextQuery = Map.of("email", "notfound@test.com");
    Map<String, String> hashedQuery = Map.of("h:email", "hash-email");

    given(hashFunction.hash(anyString()))
        .willAnswer(invocation -> "h:" + invocation.getArgument(0));
    given(hashIndexConfig.getHashIndexes()).willReturn(List.of(List.of("email")));

    given(indexHashService.generateCompositeIndexes(clearTextQuery)).willReturn(hashedQuery);
    given(broadcastService.fetchFromAllXiNodes(hashedQuery)).willReturn(Collections.emptyList());
    given(decryptionService.decrypt(Collections.emptyList())).willReturn(Collections.emptyList());

    mockMvc
        .perform(
            post(ApiEndpoints.SEARCH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clearTextQuery)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  void shouldReturnBadRequestWhenRequestBodyIsMissing() throws Exception {
    mockMvc
        .perform(post(ApiEndpoints.SEARCH).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest());

    then(indexHashService).should(never()).generateCompositeIndexes(any());
    then(broadcastService).should(never()).fetchFromAllXiNodes(any());
    then(decryptionService).should(never()).decrypt(any());
  }

  @Test
  void shouldReturnBadRequestWhenSearchQueryIsEmpty() throws Exception {
    Map<String, String> emptyQuery = Collections.emptyMap();
    mockMvc
        .perform(
            post(ApiEndpoints.SEARCH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emptyQuery)))
        .andExpect(status().isBadRequest());

    then(indexHashService).should(never()).generateCompositeIndexes(any());
    then(broadcastService).should(never()).fetchFromAllXiNodes(any());
    then(decryptionService).should(never()).decrypt(any());
  }

  @Test
  void shouldReturnBadRequestWhenHashedIndexesAreEmpty() throws Exception {
    Map<String, String> queryAttributes = Map.of("unknown", "value");

    given(hashIndexConfig.getHashIndexes())
        .willReturn(List.of(List.of("firstname"), List.of("email")));
    given(indexHashService.generateCompositeIndexes(queryAttributes))
        .willReturn(Map.of("h:unknown", "hashed-unknown"));

    mockMvc
        .perform(
            post(ApiEndpoints.SEARCH)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(queryAttributes)))
        .andExpect(status().isBadRequest())
        .andExpect(status().reason("Invalid or unsupported query attributes"));

    then(broadcastService).should(never()).fetchFromAllXiNodes(any());
    then(decryptionService).should(never()).decrypt(any());
  }

  @Test
  void shouldKeepOnlyExactMatchingIndexWhenSubsetIndexAlsoExists() throws Exception {
    Map<String, String> clearTextQuery =
        Map.of(
            "NOM_USA", "DOE",
            "PRENOM1", "JANE",
            "JONAIS", "15",
            "MONAIS", "08",
            "ANNAIS", "2001");

    String group0 = "NOM_USA_PRENOM1_JONAIS_MONAIS_ANNAIS";
    String group2 = "PRENOM1_JONAIS";

    given(hashFunction.hash(anyString()))
        .willAnswer(invocation -> "h:" + invocation.getArgument(0));
    given(hashIndexConfig.getHashIndexes())
        .willReturn(
            List.of(
                List.of("NOM_USA", "PRENOM1", "JONAIS", "MONAIS", "ANNAIS"),
                List.of("IDETU"),
                List.of("PRENOM1", "JONAIS")));

    given(indexHashService.generateCompositeIndexes(clearTextQuery))
        .willReturn(Map.of("h:" + group0, "hash-group0", "h:" + group2, "hash-group2"));
    given(broadcastService.fetchFromAllXiNodes(Map.of("h:" + group0, "hash-group0")))
        .willReturn(Collections.emptyList());
    given(decryptionService.decrypt(Collections.emptyList())).willReturn(Collections.emptyList());

    mockMvc
        .perform(
            post(ApiEndpoints.SEARCH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clearTextQuery)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(0));

    then(broadcastService).should().fetchFromAllXiNodes(Map.of("h:" + group0, "hash-group0"));
  }
}
