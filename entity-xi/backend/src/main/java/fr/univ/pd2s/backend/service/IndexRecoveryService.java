package fr.univ.pd2s.backend.service;


import java.util.AbstractMap;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IndexRecoveryService {
  /**

   */
  public Iterable<AbstractMap.SimpleEntry<String, String>> getIndexValuesFromJSON(String jsonString, Iterable<? extends Iterable<String>> indexes) {
    ArrayList<AbstractMap.SimpleEntry<String, String>> indexesList = new ArrayList();

    JsonObject jsonObject = JsonParser.parseString(jsonString).getAsJsonObject();
    
    for (Iterable<String> mainIndex : indexes) {
      for (String subIndex : mainIndex) {
        JsonElement matchInJson = jsonObject.get(subIndex);

        if(matchInJson != null) {
          indexesList.add(new AbstractMap.SimpleEntry<>(subIndex, matchInJson.toString()));
        }
      }
    }


    return indexesList;
  }
}
