package fr.univ.pd2s.backend.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IndexRecoveryService {
  /**
   * Reads a String of a JSON to extract all matching fields from a list of indexes. An index can be
   * composed of multiple sub-indexes, in which case all corresponding fields are agregated in the
   * result. If any sub-index doesn't have a corresponding field in the7 JSON entry file, the result
   * will be null.
   *
   * @param jsonString The JSON string to parse for indexes
   * @param indexes A collection of main indexes. Each main index is a collection of subindexes.
   * @return A collection of String Key/Value pairs. The key is the original index, the value is the
   *     matching field.
   */
  public Map<String, String> getIndexValuesFromJSON(
      String jsonString, Iterable<? extends Iterable<String>> indexes) {
    Map<String, String> indexesMap = new HashMap<>();

    JsonObject jsonObject = JsonParser.parseString(jsonString).getAsJsonObject();

    for (Iterable<String> mainIndex : indexes) {
      for (String subIndex : mainIndex) {
        JsonElement matchInJson = jsonObject.get(subIndex);

        if (indexesMap.containsKey(subIndex)) continue;

        if (matchInJson != null) {
          if (matchInJson.isJsonPrimitive() && matchInJson.getAsJsonPrimitive().isString()) {
            indexesMap.put(subIndex, matchInJson.getAsJsonPrimitive().getAsString());
          } else {
            indexesMap.put(subIndex, matchInJson.toString());
          }
        }
      }
    }

    return indexesMap;
  }
}
