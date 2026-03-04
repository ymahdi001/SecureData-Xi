package fr.univ.pd2s.backend.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestIndexRecoveryService {

  private final String json =
      """
    {
        "username": "user123",
        "email": "user@example.com",
        "first_name": "John",
        "last_name": "Doe",
        "age": 30,
        "location": "Cityville",
        "interests": ["Travel", "Technology"],
        "phone_number":
        {
            "landline": "+1 111-111-1111",
            "mobile": "+1 222-222-2222"
        },
        "true": true,
        "false": false,
        "null": null
    }
    """;
  private EncryptedDataService service;
  private List<List<String>> indexes;
  private Map<String, String> result;

  @BeforeEach
  @SuppressWarnings("unused")
  void setUp() {
    service = new EncryptedDataService(null, null, null, null);
    indexes = new ArrayList<>();
  }

  private void addIndexToIndexes(String[] indexArray) {
    List<String> indexList;
    indexList = Arrays.asList(indexArray);
    indexes.add(indexList);
  }

  // Single index

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithStringPrimitive() {
    addIndexToIndexes(new String[] {"username"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<String, String> elem : result.entrySet()) {
      Assertions.assertEquals("user123", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithNumberPrimitive() {
    addIndexToIndexes(new String[] {"age"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<String, String> elem : result.entrySet()) {
      Assertions.assertEquals("30", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithTruePrimitive() {
    addIndexToIndexes(new String[] {"true"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<String, String> elem : result.entrySet()) {
      Assertions.assertEquals("true", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithFalsePrimitive() {
    addIndexToIndexes(new String[] {"false"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<String, String> elem : result.entrySet()) {
      Assertions.assertEquals("false", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithNullValues() {
    addIndexToIndexes(new String[] {"null"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<String, String> elem : result.entrySet()) {
      Assertions.assertEquals("null", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithArrays() {
    addIndexToIndexes(new String[] {"interests"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<String, String> elem : result.entrySet()) {
      Assertions.assertEquals("[\"Travel\",\"Technology\"]", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithObjectValues() {
    addIndexToIndexes(new String[] {"phone_number"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<String, String> elem : result.entrySet()) {
      Assertions.assertEquals(
          "{\"landline\":\"+1 111-111-1111\",\"mobile\":\"+1 222-222-2222\"}", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldNotCrashOnMissingField() {
    addIndexToIndexes(new String[] {"missing_field"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals(0, result.entrySet().size());
  }

  // Multiple indexes (no composite index)

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithMultipleIndexesAndPrimitives() {
    addIndexToIndexes(new String[] {"first_name"});
    addIndexToIndexes(new String[] {"last_name"});
    addIndexToIndexes(new String[] {"email"});
    addIndexToIndexes(new String[] {"age"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals("John", result.get("first_name"));
    Assertions.assertEquals("Doe", result.get("last_name"));
    Assertions.assertEquals("user@example.com", result.get("email"));
    Assertions.assertEquals("30", result.get("age"));
    Assertions.assertEquals(4, result.entrySet().size());
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithMultipleIndexesAndNonPrimitives() {
    addIndexToIndexes(new String[] {"interests"});
    addIndexToIndexes(new String[] {"phone_number"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals("[\"Travel\",\"Technology\"]", result.get("interests"));
    Assertions.assertEquals(
        "{\"landline\":\"+1 111-111-1111\",\"mobile\":\"+1 222-222-2222\"}",
        result.get("phone_number"));
    Assertions.assertEquals(2, result.entrySet().size());
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithMultipleIndexesAndNullValues() {
    addIndexToIndexes(new String[] {"location"});
    addIndexToIndexes(new String[] {"null"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals("Cityville", result.get("location"));
    Assertions.assertEquals("null", result.get("null"));
    Assertions.assertEquals(2, result.entrySet().size());
  }

  @Test
  public void getIndexValuesFromJSON_shouldNotCrashOnMissingFieldMultipleIndexes() {
    addIndexToIndexes(new String[] {"username"});
    addIndexToIndexes(new String[] {"missing_field"});
    addIndexToIndexes(new String[] {"age"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals("user123", result.get("username"));
    Assertions.assertEquals("30", result.get("age"));
    Assertions.assertEquals(2, result.entrySet().size());
  }

  // Composite indexes

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithCompositeIndexesAndPrimitives() {
    addIndexToIndexes(new String[] {"first_name", "last_name"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals("John", result.get("first_name"));
    Assertions.assertEquals("Doe", result.get("last_name"));
    Assertions.assertEquals(2, result.entrySet().size());
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithCompositeIndexesAndNonPrimitives() {
    addIndexToIndexes(new String[] {"interests", "phone_number"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals("[\"Travel\",\"Technology\"]", result.get("interests"));
    Assertions.assertEquals(
        "{\"landline\":\"+1 111-111-1111\",\"mobile\":\"+1 222-222-2222\"}",
        result.get("phone_number"));
    Assertions.assertEquals(2, result.entrySet().size());
  }

  @Test
  public void getIndexValuesFromJSON_shouldGiveValidValuesIncompleteCompositeIndex() {
    addIndexToIndexes(new String[] {"age", "missing_field"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals("30", result.get("age"));
    Assertions.assertEquals(1, result.entrySet().size());
  }

  // Business scenario test

  @Test
  public void getIndexValuesFromJSON_shouldWorkInBusinessScenario() {
    addIndexToIndexes(new String[] {"username"});
    addIndexToIndexes(new String[] {"first_name", "last_name"});
    addIndexToIndexes(new String[] {"phone_number"});
    addIndexToIndexes(new String[] {"username", "missing_field"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals("user123", result.get("username"));
    Assertions.assertEquals("John", result.get("first_name"));
    Assertions.assertEquals("Doe", result.get("last_name"));
    Assertions.assertEquals(
        "{\"landline\":\"+1 111-111-1111\",\"mobile\":\"+1 222-222-2222\"}",
        result.get("phone_number"));
    Assertions.assertEquals(4, result.entrySet().size());
  }
}
