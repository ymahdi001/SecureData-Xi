package fr.univ.pd2s.backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univ.pd2s.backend.service.IndexRecoveryService;

public class TestIndexes {

    private final String json = """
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
    private Iterable<? extends Entry<String, String>> result;

    @BeforeEach
    void setUp() {
        service = new IndexRecoveryService();
        indexes = new ArrayList<>();
    }

    // Single index

    @Test
    public void getIndexValuesFromJSON_shouldWorkWithPrimitives() {
        ArrayList<String> index1 = new ArrayList<>();
        index1.add("username");
        indexes.add(index1);
        result = service.getIndexValuesFromJSON(json, indexes);

        for (Entry elem : result) {
            Assertions.assertEquals("\"user123\"", elem.getValue());
        }
    }

    @Test
    public void getIndexValuesFromJSON_shouldWorkWithArrays() {

    }

    @Test
    public void getIndexValuesFromJSON_shouldWorkWithNullValues() {

    }

    @Test
    public void getIndexValuesFromJSON_shouldWorkWithObjectValues() {

    }

    @Test
    public void getIndexValuesFromJSON_shouldNotCrashOnMissingField() {

    }

    // Multiple indexes (no composite index)

    @Test
    public void getIndexValuesFromJSON_shouldWorkWithMultipleIndexesAndPrimitives() {

    }

    @Test
    public void getIndexValuesFromJSON_shouldWorkWithMultipleIndexesAndNonPrimitives() {

    }

    @Test
    public void getIndexValuesFromJSON_shouldWorkWithMultipleIndexesAndNullValues() {

    }

    @Test
    public void getIndexValuesFromJSON_shouldNotCrashOnMissingFieldMultipleIndexes() {
        
    }

    // Composite indexes

    @Test
    public void getIndexValuesFromJSON_shouldWorkWithCompositeIndexesAndPrimitives() {

    }

    @Test
    public void getIndexValuesFromJSON_shouldWorkWithCompositeIndexesAndNonPrimitives() {

    }

    @Test
    public void getIndexValuesFromJSON_shouldGiveNullValueIncompleteCompositeIndex() {

    }

        @Test
    public void getIndexValuesFromJSON_shouldNotCrashOnMissingFieldCompositeIndexes() {
        
    }

}