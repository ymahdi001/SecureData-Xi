package fr.univ.pd2s.backend.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.AbstractMap;
import java.util.ArrayList;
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
  public Iterable<AbstractMap.SimpleEntry<Iterable<String>, String>> getIndexValuesFromJSON(
      String jsonString, Iterable<? extends Iterable<String>> indexes) {
    ArrayList<AbstractMap.SimpleEntry<Iterable<String>, String>> indexesList = new ArrayList<>();

    JsonObject jsonObject = JsonParser.parseString(jsonString).getAsJsonObject();

    for (Iterable<String> mainIndex : indexes) {
      String result = "";
      for (String subIndex : mainIndex) {
        JsonElement matchInJson = jsonObject.get(subIndex);

        if (matchInJson != null) {
          result += matchInJson.toString();
        } else {
          result = null;
          break;
        }
      }
      if (result != null) {
        indexesList.add(new AbstractMap.SimpleEntry<>(mainIndex, result));
      }
    }

    return indexesList;
  }
}
