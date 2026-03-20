package fr.pd2s.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.pd2s.backend.model.Xi;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Dynamically reads the list of Xi base URLs from an external JSON file. Updates the list in
 * real-time without restarting the application.
 */
@Service
@RequiredArgsConstructor
public class DynamicXiProvider {

  private final ObjectMapper objectMapper;

  @Value("${xi.nodes.config.file:xi-list.json}")
  private String configFilePath;

  private List<Xi> cachedList = new ArrayList<>();
  private long lastModifiedTime = 0;

  /** Returns the list of base URLs */
  public List<Xi> getXiListUrls() {
    File configFile = new File(configFilePath);

    if (!configFile.exists()) {
      return cachedList;
    }

    if (configFile.lastModified() > lastModifiedTime) {
      reloadList(configFile);
    }

    return cachedList;
  }

  private synchronized void reloadList(File file) {
    if (file.lastModified() > lastModifiedTime) {
      try {
        cachedList = objectMapper.readValue(file, new TypeReference<List<Xi>>() {});
        lastModifiedTime = file.lastModified();
      } catch (IOException e) {
      }
    }
  }
}
