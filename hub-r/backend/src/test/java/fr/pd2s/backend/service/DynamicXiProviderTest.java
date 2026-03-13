package fr.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

class DynamicXiProviderTest {

  private DynamicXiProvider dynamicXiProvider;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @TempDir Path tempDir;

  private File tempFile;

  @BeforeEach
  void setUp() throws Exception {
    dynamicXiProvider = new DynamicXiProvider(objectMapper);
    tempFile = tempDir.resolve("xi-list.json").toFile();
    ReflectionTestUtils.setField(dynamicXiProvider, "configFilePath", tempFile.getAbsolutePath());
  }

  @Test
  void shouldLoadNodesFromValidJsonFile() throws Exception {
    String json = "[\"http://ip-x1:8081\", \"http://ip-x2:8081\"]";
    Files.writeString(tempFile.toPath(), json);

    List<String> urls = dynamicXiProvider.getXiListUrls();

    assertEquals(2, urls.size());
    assertTrue(urls.contains("http://ip-x1:8081"));
  }

  @Test
  void shouldUpdateNodesInRealTimeWhenFileIsModified() throws Exception {
    Files.writeString(tempFile.toPath(), "[\"http://old-ip\"]");
    assertEquals(1, dynamicXiProvider.getXiListUrls().size());

    Files.writeString(tempFile.toPath(), "[\"http://new-ip-x1\", \"http://new-ip-x2\"]");
    tempFile.setLastModified(System.currentTimeMillis() + 2000);

    List<String> updatedUrls = dynamicXiProvider.getXiListUrls();
    assertEquals(2, updatedUrls.size());
    assertTrue(!updatedUrls.contains("http://old-ip"));
    assertTrue(updatedUrls.contains("http://new-ip-x1"));
    assertTrue(updatedUrls.contains("http://new-ip-x2"));
  }

  @Test
  void shouldReturnEmptyListWhenFileNotFound() {
    tempFile.delete();

    List<String> urls = dynamicXiProvider.getXiListUrls();
    assertNotNull(urls);
    assertTrue(urls.isEmpty());
  }

  @Test
  void shouldHandleCorruptedJsonGracefully() throws Exception {
    Files.writeString(tempFile.toPath(), "[ \"invalid-json\" : missing-bracket ");

    List<String> urls = dynamicXiProvider.getXiListUrls();

    assertTrue(urls.isEmpty());
  }

  @Test
  void shouldKeepPreviousCacheWhenFileBecomesCorruptedDuringUpdate() throws Exception {
    Files.writeString(tempFile.toPath(), "[\"http://ip-x1\", \"http://ip-x2\"]");

    List<String> initialUrls = dynamicXiProvider.getXiListUrls();
    assertEquals(2, initialUrls.size(), "Must load both existing xi");

    Thread.sleep(10);
    Files.writeString(tempFile.toPath(), "[\"http://ip-x1\", \"http://ip-x2\", missing-quotes]");
    tempFile.setLastModified(System.currentTimeMillis() + 2000);

    List<String> urlsAfterBadUpdate = dynamicXiProvider.getXiListUrls();

    assertEquals(2, urlsAfterBadUpdate.size(), "The service must retain the previous valid cache.");
    assertTrue(urlsAfterBadUpdate.contains("http://ip-x1"));
    assertTrue(urlsAfterBadUpdate.contains("http://ip-x2"));
  }
}
