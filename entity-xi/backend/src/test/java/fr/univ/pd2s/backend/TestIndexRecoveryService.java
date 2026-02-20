package fr.univ.pd2s.backend;

import fr.univ.pd2s.backend.service.IndexRecoveryService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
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
  private IndexRecoveryService service;
  private List<List<String>> indexes;
  private Iterable<? extends Entry<Iterable<String>, String>> result;

  @BeforeEach
  @SuppressWarnings("unused")
  void setUp() {
    service = new IndexRecoveryService();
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

    for (Entry<Iterable<String>, String> elem : result) {
      Assertions.assertEquals("\"user123\"", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithNumberPrimitive() {
    addIndexToIndexes(new String[] {"age"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<Iterable<String>, String> elem : result) {
      Assertions.assertEquals("30", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithTruePrimitive() {
    addIndexToIndexes(new String[] {"true"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<Iterable<String>, String> elem : result) {
      Assertions.assertEquals("true", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithFalsePrimitive() {
    addIndexToIndexes(new String[] {"false"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<Iterable<String>, String> elem : result) {
      Assertions.assertEquals("false", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithNullValues() {
    addIndexToIndexes(new String[] {"null"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<Iterable<String>, String> elem : result) {
      Assertions.assertEquals("null", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithArrays() {
    addIndexToIndexes(new String[] {"interests"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<Iterable<String>, String> elem : result) {
      Assertions.assertEquals("[\"Travel\",\"Technology\"]", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithObjectValues() {
    addIndexToIndexes(new String[] {"phone_number"});
    result = service.getIndexValuesFromJSON(json, indexes);

    for (Entry<Iterable<String>, String> elem : result) {
      Assertions.assertEquals(
          "{\"landline\":\"+1 111-111-1111\",\"mobile\":\"+1 222-222-2222\"}", elem.getValue());
    }
  }

  @Test
  public void getIndexValuesFromJSON_shouldNotCrashOnMissingField() {
    addIndexToIndexes(new String[] {"missing_field"});
    result = service.getIndexValuesFromJSON(json, indexes);

    Assertions.assertEquals(false, result.iterator().hasNext());
  }

  // Multiple indexes (no composite index)

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithMultipleIndexesAndPrimitives() {
    addIndexToIndexes(new String[] {"first_name"});
    addIndexToIndexes(new String[] {"last_name"});
    addIndexToIndexes(new String[] {"email"});
    addIndexToIndexes(new String[] {"age"});

    Iterator<? extends Entry<Iterable<String>, String>> resultIt =
        service.getIndexValuesFromJSON(json, indexes).iterator();

    Assertions.assertEquals("\"John\"", resultIt.next().getValue());
    Assertions.assertEquals("\"Doe\"", resultIt.next().getValue());
    Assertions.assertEquals("\"user@example.com\"", resultIt.next().getValue());
    Assertions.assertEquals("30", resultIt.next().getValue());
    Assertions.assertEquals(false, resultIt.hasNext());
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithMultipleIndexesAndNonPrimitives() {
    addIndexToIndexes(new String[] {"interests"});
    addIndexToIndexes(new String[] {"phone_number"});

    Iterator<? extends Entry<Iterable<String>, String>> resultIt =
        service.getIndexValuesFromJSON(json, indexes).iterator();

    Assertions.assertEquals("[\"Travel\",\"Technology\"]", resultIt.next().getValue());
    Assertions.assertEquals(
        "{\"landline\":\"+1 111-111-1111\",\"mobile\":\"+1 222-222-2222\"}",
        resultIt.next().getValue());
    Assertions.assertEquals(false, resultIt.hasNext());
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithMultipleIndexesAndNullValues() {
    addIndexToIndexes(new String[] {"location"});
    addIndexToIndexes(new String[] {"null"});

    Iterator<? extends Entry<Iterable<String>, String>> resultIt =
        service.getIndexValuesFromJSON(json, indexes).iterator();

    Assertions.assertEquals("\"Cityville\"", resultIt.next().getValue());
    Assertions.assertEquals("null", resultIt.next().getValue());
    Assertions.assertEquals(false, resultIt.hasNext());
  }

  @Test
  public void getIndexValuesFromJSON_shouldNotCrashOnMissingFieldMultipleIndexes() {
    addIndexToIndexes(new String[] {"username"});
    addIndexToIndexes(new String[] {"missing_field"});
    addIndexToIndexes(new String[] {"age"});

    Iterator<? extends Entry<Iterable<String>, String>> resultIt =
        service.getIndexValuesFromJSON(json, indexes).iterator();

    Assertions.assertEquals("\"user123\"", resultIt.next().getValue());
    Assertions.assertEquals("30", resultIt.next().getValue());
    Assertions.assertEquals(false, resultIt.hasNext());
  }

  // Composite indexes

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithCompositeIndexesAndPrimitives() {
    addIndexToIndexes(new String[] {"first_name", "last_name"});

    Iterator<? extends Entry<Iterable<String>, String>> resultIt =
        service.getIndexValuesFromJSON(json, indexes).iterator();

    Assertions.assertEquals("\"John\"\"Doe\"", resultIt.next().getValue());
    Assertions.assertEquals(false, resultIt.hasNext());
  }

  @Test
  public void getIndexValuesFromJSON_shouldWorkWithCompositeIndexesAndNonPrimitives() {
    addIndexToIndexes(new String[] {"interests", "phone_number"});

    Iterator<? extends Entry<Iterable<String>, String>> resultIt =
        service.getIndexValuesFromJSON(json, indexes).iterator();

    Assertions.assertEquals(
        "[\"Travel\",\"Technology\"]{\"landline\":\"+1 111-111-1111\",\"mobile\":\"+1 222-222-2222\"}",
        resultIt.next().getValue());
    Assertions.assertEquals(false, resultIt.hasNext());
  }

  @Test
  public void getIndexValuesFromJSON_shouldGiveNullValueIncompleteCompositeIndex() {
    addIndexToIndexes(new String[] {"age", "missing_field"});

    Iterator<? extends Entry<Iterable<String>, String>> resultIt =
        service.getIndexValuesFromJSON(json, indexes).iterator();

    Assertions.assertEquals(false, resultIt.hasNext());
  }

  // Business scenario test

  @Test
  public void getIndexValuesFromJSON_shouldWorkInBusinessScenario() {
    addIndexToIndexes(new String[] {"username"});
    addIndexToIndexes(new String[] {"first_name", "last_name"});
    addIndexToIndexes(new String[] {"phone_number"});
    addIndexToIndexes(new String[] {"username", "missing_field"});

    Iterator<? extends Entry<Iterable<String>, String>> resultIt =
        service.getIndexValuesFromJSON(json, indexes).iterator();

    Assertions.assertEquals("\"user123\"", resultIt.next().getValue());
    Assertions.assertEquals("\"John\"\"Doe\"", resultIt.next().getValue());
    Assertions.assertEquals(
        "{\"landline\":\"+1 111-111-1111\",\"mobile\":\"+1 222-222-2222\"}",
        resultIt.next().getValue());
    Assertions.assertEquals(false, resultIt.hasNext());
  }
}
